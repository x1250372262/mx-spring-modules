/**
 * 摄像头模块
 * ------------------------------------------------------------------
 * 负责：权限检测、getUserMedia 降级链、video 就绪等待、流释放。
 */

export class CameraError extends Error {
  constructor(code, message) {
    super(message || code);
    this.name = 'CameraError';
    this.code = code;
  }
}

export const CAMERA_MESSAGE = {
  INSECURE: '当前页面不是安全连接（HTTPS），无法调用摄像头',
  UNSUPPORTED: '当前浏览器不支持摄像头调用',
  PERMISSION_DENIED: '摄像头权限被拒绝，请在浏览器设置中允许后重试',
  NO_CAMERA: '未检测到可用的摄像头',
  CAMERA_BUSY: '摄像头被其他应用占用，请关闭后重试',
  PERMISSION_PENDING: '未收到摄像头授权，请允许后重试',
  NOT_READY: '摄像头启动超时，请重试',
  UNKNOWN: '摄像头启动失败，请重试',
};

/** 是否为安全上下文（https 或 localhost） */
export function isSecureContextOk() {
  return typeof window.isSecureContext === 'boolean'
    ? window.isSecureContext
    : ['https:', 'file:'].includes(location.protocol) || ['localhost', '127.0.0.1'].includes(location.hostname);
}

/** 浏览器是否暴露了摄像头 API */
export function isCameraSupported() {
  return !!(navigator.mediaDevices && typeof navigator.mediaDevices.getUserMedia === 'function');
}

/*
 * 降级链
 * ------------------------------------------------------------------
 * 纵向视野 = 画面能看到的上下范围，直接决定“人脸在取景框里多大”。
 * 同一台手机：16:9 的纵向视野只有 4:3 的 75%，脸就会顶满取景框。
 * 所以整条链都在尽量拿到 4:3（或更“方”）的流，拿不到才逐级放开。
 */
const CONSTRAINT_CHAIN = ({ facingMode, aspectRatio, idealWidth, idealHeight }) => [
  // 1) 首选：高清 4:3，exact 保证真是这个比例，不支持就抛错走下一档
  {
    audio: false,
    video: {
      facingMode: { ideal: facingMode },
      width: { ideal: idealWidth },
      height: { ideal: idealHeight },
      aspectRatio: { exact: aspectRatio },
      frameRate: { ideal: 24, max: 30 },
    },
  },
  // 2) 标清 4:3。很多安卓 WebView 会无视 ideal 尺寸直接给 1280x720，
  //    这一档用 exact 尺寸把 640x480 钉死，人脸一定比 16:9 小一圈
  { audio: false, video: { facingMode: { ideal: facingMode }, width: { exact: 640 }, height: { exact: 480 } } },
  // 3) 尺寸也放开，只要比例
  {
    audio: false,
    video: { facingMode: { ideal: facingMode }, aspectRatio: { ideal: aspectRatio } },
  },
  // 4) 只锁前置
  { audio: false, video: { facingMode } },
  // 5) 完全放开（某些安卓机型和 WebView 只认这一种）
  { audio: false, video: true },
];

/**
 * 出错时的环境快照
 * ------------------------------------------------------------------
 * “权限被拒”在安卓上有三个完全不同的来源，界面上的中文提示长得一模一样，
 * 但解法天差地别：
 *   1. secure=0          页面不是安全上下文（http、或证书没被信任）
 *   2. 有 mediaDevices 且 secure=1，仍然 NotAllowedError
 *                        WebView 容器没放开 WebChromeClient.onPermissionRequest
 *                        此时 App 系统权限开了也没用，不是同一个开关
 *   3. 同上报 SecurityError  证书错误被忽略后，Chromium 把源当成不可信
 * 所以把判定依据跟提示一起打出来，不然只能盲猜。
 * 排查完可以把这个 tail 去掉。
 */
function envTag(err) {
  const parts = [];
  if (err && err.name) parts.push(err.name);
  parts.push(location.protocol.replace(':', ''));
  parts.push(`secure=${window.isSecureContext ? 1 : 0}`);
  parts.push(navigator.mediaDevices ? 'md=1' : 'md=0');
  return `（${parts.join(' ') }）`;
}

function mapError(err) {
  const name = err && err.name;
  switch (name) {
    case 'NotAllowedError':
    case 'PermissionDeniedError':
    case 'SecurityError':
      return new CameraError('PERMISSION_DENIED', CAMERA_MESSAGE.PERMISSION_DENIED + envTag(err));
    case 'NotFoundError':
    case 'DevicesNotFoundError':
      return new CameraError('NO_CAMERA', CAMERA_MESSAGE.NO_CAMERA + envTag(err));
    case 'NotReadableError':
    case 'TrackStartError':
      return new CameraError('CAMERA_BUSY', CAMERA_MESSAGE.CAMERA_BUSY + envTag(err));
    case 'OverconstrainedError':
    case 'ConstraintNotSatisfiedError':
      return new CameraError('CONSTRAINT', '摄像头不支持该参数，请重试');
    default:
      return new CameraError('UNKNOWN', ((err && err.message) || CAMERA_MESSAGE.UNKNOWN) + envTag(err));
  }
}

/**
 * 摄像头环境诊断
 * ------------------------------------------------------------------
 * “权限被拒”在 WebView 里有四种完全不同的成因，界面上提示长得一模一样，
 * 但解法天差地别，所以把判定依据一次打全：
 *   1. policy=false         Permissions Policy 直接禁用。此时 getUserMedia
 *                           抛 NotAllowedError，而且不会弹授权框
 *   2. state=denied         内核缓存了拒绝记录，之后不再询问
 *   3. state=prompt 仍报错  本该弹框却没弹，容器层没放开权限桥
 *   4. videoinput 为 0      内核根本没把摄像头暴露给网页
 * 每步都单独兜住，任何异常只打印不抛出，不能影响开摄像头的主流程。
 * 定位完可以整段删掉。
 */
async function diagnoseCameraEnv() {
  // 1) Permissions Policy：响应头和容器两侧的规则取交集
  try {
    const fp = document.featurePolicy;
    if (fp) {
      console.log(
        '[cam] policy',
        'camera=' + fp.allowsFeature('camera'),
        'mic=' + fp.allowsFeature('microphone'),
        'motion=' + fp.allowsFeature('deviceorientation'),
      );
      try {
        console.log('[cam] camera allowlist =', JSON.stringify(fp.getAllowlistForFeature('camera')));
      } catch (_) {
        // 老版本没有 getAllowlistForFeature
      }
    } else {
      console.log('[cam] featurePolicy 不可用');
    }
  } catch (_) {
    /* noop */
  }

  // 2) 权限状态：prompt 说明还没决定过，denied 说明已经被记住
  try {
    const st = await navigator.permissions.query({ name: 'camera' });
    console.log('[cam] permission state =', st.state);
  } catch (e) {
    console.log('[cam] permissions.query(camera) 不可用:', e && e.name);
  }

  // 3) 设备列表：拿不到 videoinput，说明摄像头没暴露给网页
  try {
    const list = await navigator.mediaDevices.enumerateDevices();
    const video = list.filter((d) => d.kind === 'videoinput');
    console.log('[cam] videoinput =', video.length, JSON.stringify(video.map((d) => d.label || '(空)')));
  } catch (e) {
    console.log('[cam] enumerateDevices 失败:', e && e.name);
  }

  // 4) 是否被嵌在 iframe 里
  //    web-view 若是 iframe 实现的，父级没给 allow="camera" 就会得到空策略。
  //    顶层文档和 iframe 的 policy 来源完全不同，必须先分清楚。
  try {
    let topHref = '(同窗口)';
    try {
      topHref = window.top.location.href;
    } catch (e) {
      topHref = '(跨域不可读)';
    }
    console.log('[cam] isIframe =', window.top !== window.self, '| top =', topHref);
  } catch (e) {
    console.log('[cam] isIframe 检查失败:', e && e.name);
  }

  // 5) 响应头到底有没有到达浏览器
  //    拿不到这个头，说明中间某层把它吃掉了；拿到了还是 false，说明是被容器压掉的。
  try {
    const r = await fetch(location.href, { cache: 'no-store' });
    console.log('[cam] 回读 Permissions-Policy =', r.headers.get('Permissions-Policy'));
  } catch (e) {
    console.log('[cam] 回读响应头失败:', e && e.name);
  }

  // 6) 对照组：fullscreen 是默认放开的
  //    如果它也是 false，说明 allowsFeature() 在这个 WebView 里根本不可信，
  //    那前面 camera=false 就不能当结论用
  try {
    console.log('[cam] 对照 fullscreen =', document.featurePolicy && document.featurePolicy.allowsFeature('fullscreen'));
  } catch (e) {
    /* noop */
  }
}

/**
 * getUserMedia 加超时
 * ------------------------------------------------------------------
 * 浏览器授权弹窗在用户点击前既不 resolve 也不 reject，
 * 不处理的话页面会永远卡在"正在启动摄像头"。
 */
function getUserMediaWithTimeout(constraints, timeout = 25000) {
  return new Promise((resolve, reject) => {
    let settled = false;

    const timer = setTimeout(() => {
      if (settled) return;
      settled = true;
      reject(new CameraError('PERMISSION_PENDING', CAMERA_MESSAGE.PERMISSION_PENDING));
    }, timeout);

    navigator.mediaDevices.getUserMedia(constraints).then(
      (stream) => {
        if (settled) {
          // 超时之后才拿到的流，直接释放，避免摄像头一直开着
          stream.getTracks().forEach((t) => {
            try {
              t.stop();
            } catch (_) {
              /* noop */
            }
          });
          return;
        }
        settled = true;
        clearTimeout(timer);
        resolve(stream);
      },
      (err) => {
        if (settled) return;
        settled = true;
        clearTimeout(timer);
        reject(err);
      },
    );
  });
}

/**
 * 打开摄像头并绑定到 video 元素
 * @returns {Promise<MediaStream>}
 */
export async function openCamera(
  videoEl,
  { facingMode = 'user', aspectRatio = 9 / 16, idealWidth = 720, idealHeight = 1280 } = {},
) {
  if (!isSecureContextOk()) throw new CameraError('INSECURE', CAMERA_MESSAGE.INSECURE);
  if (!isCameraSupported()) throw new CameraError('UNSUPPORTED', CAMERA_MESSAGE.UNSUPPORTED);

  // 临时诊断：定位 getUserMedia 卡在哪一层，定位完连同函数一起删掉
  await diagnoseCameraEnv();

  let stream = null;
  let lastErr = null;

  for (const constraints of CONSTRAINT_CHAIN({ facingMode, aspectRatio, idealWidth, idealHeight })) {
    try {
      stream = await getUserMediaWithTimeout(constraints);
      break;
    } catch (err) {
      lastErr = err;
      // 权限被拒 / 授权弹窗一直没人点，都不再尝试后面的组合
      if (['NotAllowedError', 'PermissionDeniedError', 'SecurityError', 'PERMISSION_PENDING'].includes(
        err && err.name,
      )) {
        throw err instanceof CameraError ? err : mapError(err);
      }
    }
  }

  if (!stream) throw mapError(lastErr);

  videoEl.srcObject = stream;
  videoEl.setAttribute('playsinline', '');
  videoEl.setAttribute('webkit-playsinline', '');
  videoEl.muted = true;
  videoEl.autoplay = true;

  try {
    await videoEl.play();
  } catch (_) {
    // iOS 上偶发 play() 被拒，waitForVideoReady 会继续兜底等待首帧
  }

  await waitForVideoReady(videoEl);
  return stream;
}

/** 等待 video 拿到首帧尺寸 */
export function waitForVideoReady(videoEl, timeout = 10000) {
  return new Promise((resolve, reject) => {
    if (videoEl.videoWidth > 0 && videoEl.readyState >= 2) return resolve();

    let done = false;
    const finish = (ok) => {
      if (done) return;
      done = true;
      clearTimeout(timer);
      videoEl.removeEventListener('loadedmetadata', onReady);
      videoEl.removeEventListener('canplay', onReady);
      videoEl.removeEventListener('resize', onReady);
      ok ? resolve() : reject(new CameraError('NOT_READY', CAMERA_MESSAGE.NOT_READY));
    };

    const onReady = () => {
      if (videoEl.videoWidth > 0) finish(true);
    };

    const timer = setTimeout(() => finish(false), timeout);
    videoEl.addEventListener('loadedmetadata', onReady);
    videoEl.addEventListener('canplay', onReady);
    videoEl.addEventListener('resize', onReady);
    onReady();
  });
}

/** 释放摄像头 */
export function closeCamera(videoEl, stream) {
  const s = stream || (videoEl && videoEl.srcObject);
  if (s && typeof s.getTracks === 'function') {
    s.getTracks().forEach((t) => {
      try {
        t.stop();
      } catch (_) {
        /* noop */
      }
    });
  }
  if (videoEl) {
    try {
      videoEl.pause();
    } catch (_) {
      /* noop */
    }
    videoEl.srcObject = null;
  }
}

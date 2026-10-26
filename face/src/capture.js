/**
 * 抓帧
 * ------------------------------------------------------------------
 * 从 video 当前画面裁一张 3:4 竖版 JPEG。
 * 不依赖任何人脸检测，直接按画面中心裁（人脸本来就该在中间）。
 */

/**
 * 计算居中裁剪区域（视频原始像素坐标）
 * ------------------------------------------------------------------
 * 取画面中间能放下的最大 3:4 区域，与预览里椭圆框看到的是同一块，
 * 做到"拍到什么就看到什么"，也不会把下巴、额头裁掉。
 * @param {HTMLVideoElement} videoEl
 * @param {number} aspect 宽/高，0.75 即 3:4
 */
export function computeCenterCrop(videoEl, aspect = 0.75) {
  const vw = videoEl.videoWidth;
  const vh = videoEl.videoHeight;
  if (!vw || !vh) return { x: 0, y: 0, w: vw || 1, h: vh || 1 };

  // 横屏流（1280x720）用满高度、居中取宽；竖屏流（720x1280）用满宽度
  const w = Math.min(vw, vh * aspect);
  const h = w / aspect;

  return {
    x: (vw - w) / 2,
    y: (vh - h) / 2,
    w,
    h,
  };
}

/**
 * 抓一帧
 * @returns {Promise<Blob>}
 */
export function grabFrame(
  videoEl,
  { maxWidth = 900, quality = 0.9, mirror = false, aspect = 0.75 } = {},
) {
  return new Promise((resolve, reject) => {
    if (!videoEl || !videoEl.videoWidth) {
      reject(new Error('视频尚未就绪'));
      return;
    }

    const crop = computeCenterCrop(videoEl, aspect);
    const scale = Math.min(1, maxWidth / crop.w);
    const outW = Math.max(1, Math.round(crop.w * scale));
    const outH = Math.max(1, Math.round(crop.h * scale));

    const canvas = document.createElement('canvas');
    canvas.width = outW;
    canvas.height = outH;
    const ctx = canvas.getContext('2d');
    ctx.imageSmoothingEnabled = true;
    ctx.imageSmoothingQuality = 'high';

    if (mirror) {
      ctx.translate(outW, 0);
      ctx.scale(-1, 1);
    }

    try {
      ctx.drawImage(videoEl, crop.x, crop.y, crop.w, crop.h, 0, 0, outW, outH);
    } catch (err) {
      reject(err);
      return;
    }

    if (typeof canvas.toBlob === 'function') {
      canvas.toBlob((b) => (b ? resolve(b) : reject(new Error('抓帧失败'))), 'image/jpeg', quality);
    } else {
      try {
        resolve(dataURLToBlob(canvas.toDataURL('image/jpeg', quality)));
      } catch (err) {
        reject(err);
      }
    }
  });
}

/** 兼容不支持 canvas.toBlob 的老 WebView */
function dataURLToBlob(dataUrl) {
  const [head, body] = dataUrl.split(',');
  const mime = (head.match(/:(.*?);/) || [, 'image/jpeg'])[1];
  const bin = atob(body);
  const arr = new Uint8Array(bin.length);
  for (let i = 0; i < bin.length; i++) arr[i] = bin.charCodeAt(i);
  return new Blob([arr], { type: mime });
}

export function blobToDataURL(blob) {
  return new Promise((resolve) => {
    const reader = new FileReader();
    reader.onload = () => resolve(String(reader.result));
    reader.onerror = () => resolve('');
    reader.readAsDataURL(blob);
  });
}

/**
 * 连拍
 * ------------------------------------------------------------------
 * 转头活体需要一串连续帧：用户在这段时间里把脸转出去再转回来，
 * 后端根据这一串帧判断“有没有真转过”并挑出回正的那一帧去识别。
 *
 * 几个实现细节：
 *   1. 用起始时间对齐下一帧的截止点，而不是“拍完再等 intervalMs”——
 *      后者会把每帧的 toDataURL 耗时累加进去，拍到最后会明显超过预期时长。
 *   2. 单帧失败不中断，直接跳过：丢一两帧由后端按帧数容忍，
 *      比整个会话失败让用户重来体验好。
 *   3. 返回 base64 与 dataUrl 两份：前者上传用，后者结果页缩略图用。
 *   4. onFrame 回调故意不 await：探针是并行的，不能拖慢连拍节奏。
 *   5. shouldStop 每帧开头检查一次，用于“转完就提前收工”。
 *
 * @param {object} opt
 * @param {number} [opt.count] 最多拍多少帧
 * @param {number} [opt.intervalMs] 帧间隔
 * @param {(idx:number, base64:string)=>void} [opt.onFrame] 每拍成一帧回调一次
 * @param {()=>boolean} [opt.shouldStop] 返回 true 则不再拍下一帧
 * @returns {Promise<Array<{base64:string, dataUrl:string}>>}
 */
export async function grabBurst(
  videoEl,
  {
    count = 8,
    intervalMs = 120,
    maxWidth = 640,
    quality = 0.9,
    mirror = false,
    aspect = 0.75,
    onFrame = null,
    shouldStop = null,
  } = {},
) {
  const frames = [];
  const started = performance.now();

  for (let i = 0; i < count; i++) {
    // 已判定“转回来了”就不再浪费一帧的时间
    if (shouldStop && shouldStop()) break;
    if (!videoEl || !videoEl.videoWidth) break;

    try {
      const blob = await grabFrame(videoEl, { maxWidth, quality, mirror, aspect });
      const dataUrl = await blobToDataURL(blob);
      const base64 = dataUrl.split(',')[1] || '';
      if (base64) {
        frames.push({ base64, dataUrl });
        // 不 await：探针请求还没回来也要继续拍下一帧
        if (onFrame) onFrame(frames.length - 1, base64);
      }
    } catch (_) {
      /* 单帧失败不影响其余帧 */
    }

    const next = started + (i + 1) * intervalMs;
    const wait = next - performance.now();
    if (wait > 0) await new Promise((r) => setTimeout(r, wait));
  }

  return frames;
}

/**
 * 预览渲染
 * ------------------------------------------------------------------
 * canvas 始终铺满全屏（这样在所有内核上都稳），但只把画面画进
 * 取景框（椭圆）那一块矩形里，其余区域保持透明，由遮罩盖成纯黑。
 *
 * 为什么不用 object-fit / CSS transform / 圆角容器裁切：
 * 部分安卓 WebView 在 <video> 上叠 transform、或在圆角 overflow:hidden
 * 容器里放 canvas，会出现只渲染一半、整块黑屏等问题。
 * 自己算源区域、目标区域最稳，镜像也在这里做。
 */

const MAX_DPR = 2; // 画布最多放大 2 倍，再高手机会卡

/**
 * @param {HTMLVideoElement} videoEl  只负责取流的 video
 * @param {HTMLCanvasElement} canvasEl 全屏画布
 * @param {HTMLElement} frameEl       取景框（.frame-wrap），决定画面画在哪
 * @param {() => void} [onFail]       canvas 画不出来时回调，调用方降级
 */
export function createPreview(videoEl, canvasEl, frameEl, onFail) {
  const ctx = canvasEl.getContext('2d');
  let raf = 0;
  let running = false;
  let failed = false;
  let box = null; // 缓存画布与取景框的像素尺寸，避免每帧读布局

  function measure() {
    const dpr = Math.min(window.devicePixelRatio || 1, MAX_DPR);
    const cv = canvasEl.getBoundingClientRect();
    const fr = frameEl.getBoundingClientRect();
    const W = Math.max(1, Math.round((cv.width || window.innerWidth) * dpr));
    const H = Math.max(1, Math.round((cv.height || window.innerHeight) * dpr));
    box = {
      W,
      H,
      // 取景框在画布里的位置，换成画布像素坐标
      x: Math.round((fr.left - cv.left) * dpr),
      y: Math.round((fr.top - cv.top) * dpr),
      w: Math.max(1, Math.round(fr.width * dpr)),
      h: Math.max(1, Math.round(fr.height * dpr)),
    };
  }

  function draw() {
    // 布局还没就绪时取景框会量到 0，自动重测直至正常
    if (!box || box.w < 4 || box.h < 4) measure();
    if (!box) return;
    const { W, H, x, y, w, h } = box;

    // 画布分辨率跟着 CSS 尺寸走，变了才重设（重设会清空画布）
    if (canvasEl.width !== W || canvasEl.height !== H) {
      canvasEl.width = W;
      canvasEl.height = H;
    } else {
      ctx.clearRect(0, 0, W, H);
    }

    const vw = videoEl.videoWidth;
    const vh = videoEl.videoHeight;
    if (!vw || !vh) return;

    // 在取景框里按 cover 取源区域：取能盖住框的最大区域，居中
    const scale = Math.max(w / vw, h / vh);
    const sw = w / scale;
    const sh = h / scale;
    const sx = (vw - sw) / 2;
    const sy = (vh - sh) / 2;

    ctx.save();

    // 直接在画布上裁成椭圆：画面只在圈内，圈外留给纯黑背景。
    // 不依赖 CSS 的圆角裁切 / box-shadow 挖洞，那些在部分内核上不可靠。
    ctx.beginPath();
    ctx.ellipse(x + w / 2, y + h / 2, w / 2, h / 2, 0, 0, Math.PI * 2);
    ctx.clip();

    ctx.translate(x + w, y);
    ctx.scale(-1, 1); // 镜像，照镜子的直觉
    try {
      ctx.drawImage(videoEl, sx, sy, sw, sh, 0, 0, w, h);
    } catch (_) {
      // 极少数内核不允许把视频帧画到 canvas，交给调用方降级
      if (!failed) {
        failed = true;
        running = false;
        if (onFail) onFail();
      }
    }
    ctx.restore();
  }

  function loop() {
    if (!running) return;
    draw();
    raf = requestAnimationFrame(loop);
  }

  return {
    start() {
      if (running || failed) return;
      running = true;
      measure();
      loop();
    },

    stop() {
      running = false;
      if (raf) cancelAnimationFrame(raf);
      raf = 0;
    },

    /** 窗口尺寸、旋转屏、取景框变化时重新测量 */
    resize() {
      measure();
      draw();
    },
  };
}

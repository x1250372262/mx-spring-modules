/**
 * 画质检测（纯 canvas 计算，不依赖任何模型）
 * ------------------------------------------------------------------
 * 只做两件事：平均亮度、拉普拉斯方差（清晰度）。
 * 拍摄前用来提示"光线暗/画面糊"，不做人脸判断——那个交给后端。
 */

const SAMPLE_SIZE = 160;
const SAMPLE_INTERVAL = 150;

const clamp = (v, lo, hi) => (v < lo ? lo : v > hi ? hi : v);

function laplacianVariance(gray, w, h) {
  let sum = 0;
  let sumSq = 0;
  let n = 0;
  for (let y = 1; y < h - 1; y++) {
    const row = y * w;
    for (let x = 1; x < w - 1; x++) {
      const i = row + x;
      const lap = 4 * gray[i] - gray[i - 1] - gray[i + 1] - gray[i - w] - gray[i + w];
      sum += lap;
      sumSq += lap * lap;
      n++;
    }
  }
  if (!n) return 0;
  const mean = sum / n;
  return Math.max(0, sumSq / n - mean * mean);
}

export class QualityProbe {
  constructor() {
    this.canvas = document.createElement('canvas');
    this.canvas.width = SAMPLE_SIZE;
    this.canvas.height = SAMPLE_SIZE;
    this.ctx = this.canvas.getContext('2d', { willReadFrequently: true });
    this.gray = new Float32Array(SAMPLE_SIZE * SAMPLE_SIZE);
    this.value = { brightness: 0, sharpness: 0, sampled: false };
    this.lastSampleAt = 0;
  }

  invalidate() {
    this.lastSampleAt = 0;
    this.value = { brightness: 0, sharpness: 0, sampled: false };
  }

  /**
   * 采样画面中心区域
   * @param {HTMLVideoElement} videoEl
   * @param {number} now performance.now()
   */
  sample(videoEl, now) {
    if (!videoEl || !videoEl.videoWidth) return this.value;
    if (now - this.lastSampleAt < SAMPLE_INTERVAL) return this.value;
    this.lastSampleAt = now;

    const vw = videoEl.videoWidth;
    const vh = videoEl.videoHeight;
    const side = Math.min(vw, vh) * 0.6;
    const sx = clamp((vw - side) / 2, 0, vw - side);
    const sy = clamp((vh - side) / 2, 0, vh - side);

    try {
      this.ctx.drawImage(videoEl, sx, sy, side, side, 0, 0, SAMPLE_SIZE, SAMPLE_SIZE);
    } catch (_) {
      return this.value;
    }

    const data = this.ctx.getImageData(0, 0, SAMPLE_SIZE, SAMPLE_SIZE).data;
    let luma = 0;
    for (let i = 0, p = 0; i < data.length; i += 4, p++) {
      const g = 0.299 * data[i] + 0.587 * data[i + 1] + 0.114 * data[i + 2];
      this.gray[p] = g;
      luma += g;
    }

    this.value = {
      brightness: Math.round(luma / (SAMPLE_SIZE * SAMPLE_SIZE)),
      sharpness: Math.round(laplacianVariance(this.gray, SAMPLE_SIZE, SAMPLE_SIZE)),
      sampled: true,
    };
    return this.value;
  }
}

/**
 * 判断光线与清晰度
 * @returns {{ ok: boolean, text: string }}
 */
export function evaluateLight(light, th) {
  if (!light || !light.sampled) return { ok: true, text: '' };
  if (light.brightness < th.brightnessMin) return { ok: false, text: '光线偏暗，请面向光源' };
  if (light.brightness > th.brightnessMax) return { ok: false, text: '光线过强，请避开强光' };
  if (light.sharpness < th.sharpnessMin) return { ok: false, text: '画面有点模糊，请拿稳手机' };
  return { ok: true, text: '' };
}

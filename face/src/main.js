/**
 * 主流程
 * ------------------------------------------------------------------
 * 识别（默认）：
 *   点开始 → 开摄像头 → 提示"轻轻转头" → 连拍（上限 10 秒，转完提前结束）
 *   → 关摄像头 → POST 给后台 → 后台先判活体，再用回正那一帧识别
 *
 * 录入（?mode=enroll）：
 *   倒计时 → 拍 1 张正面 → 后台校验质量与姿态
 *      合格 → 保存特征，完成
 *      不合格 → 按后台返回的具体原因重拍（最多 stepRetry 次）
 *
 * 前端不做任何人脸识别，只负责取景、倒计时、抓帧、通过 HTTP 传图。
 * 转头活体判定完全在后端（见 FaceLivenessChecker），
 * 前端只保证帧的连续与间隔，不做任何“转没转”的判断。
 */

import { CONFIG } from '../config.js';
import {
  openCamera,
  closeCamera,
  isSecureContextOk,
  isCameraSupported,
  CAMERA_MESSAGE,
} from './camera.js';
import { QualityProbe, evaluateLight } from './quality.js';
import { grabFrame, grabBurst, blobToDataURL } from './capture.js';
import { createPreview } from './preview.js';
import { request, probeFrame, close as closeSocket } from './api.js';
import { sendResult, sendClose } from './bridge.js';
import { createUI } from './ui.js';

const ui = createUI();
const params = new URLSearchParams(location.search);

/** 录入 or 识别。默认识别 */
const MODE = params.get('mode') === 'enroll' ? 'enroll' : 'verify';

/** 识别只有一步，录入有三步 */
const STEPS = MODE === 'enroll' ? CONFIG.enrollSteps : [CONFIG.enrollSteps[0]];

const TH = CONFIG.thresholds;
const CFG = CONFIG.biz;

const state = {
  phase: 'idle',
  stream: null,
  preview: null, // canvas 预览渲染器，与 stream 同生命周期
  probe: new QualityProbe(),
  shots: [], // { step, base64, dataUrl }
  attempts: 0,
  busy: false,
  aborted: false,
  debug: false,
  onPrimary: null,
  onSecondary: null,
};

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

const vib = (p) => {
  try {
    navigator.vibrate && navigator.vibrate(p);
  } catch (_) {
    /* noop */
  }
};

const employeeId = () => params.get('employeeId') || CFG.employeeId;

/** 录入时的姓名：?name= > config.biz.employeeName > employeeId */
const employeeName = () => params.get('name') || CFG.employeeName || employeeId();

/** 关摄像头，同时停掉 canvas 预览 */
function stopCamera() {
  if (state.preview) {
    state.preview.stop();
    state.preview = null;
  }
  closeCamera(ui.refs.camera, state.stream);
  state.stream = null;
}

/**
 * 把可视区高度写成 CSS 变量
 * 安卓浏览器的 100vh 是地址栏收起后的最大高度，比实际可视区高，
 * 直接用它会把底部按钮顶出屏幕。
 */
function syncViewportHeight() {
  const h = window.innerHeight || document.documentElement.clientHeight || 0;
  if (h > 100) document.documentElement.style.setProperty('--app-h', `${h}px`);
}

/**
 * 取景框尺寸
 * ------------------------------------------------------------------
 * 直接算成像素写进 style，不用 CSS 的 aspect-ratio / min()：
 * 这两个特性在部分 WebView 上算不出来，宽高会变成 0，
 * 椭圆和挖洞遮罩跟着一起消失，表现就是整屏全黑、连圈都看不到。
 */
function layoutFrame() {
  const app = ui.refs.app;
  const frame = ui.refs.frameWrap;
  if (!app || !frame) return;

  const h = (el) => (el ? el.offsetHeight : 0);
  const showSteps = MODE === 'enroll';

  // 竖向：屏高 - 顶栏 - 底栏 - 提示文案 - 进度点 - 间距 - 余量
  const availH =
    app.clientHeight -
    h(ui.refs.topbar) -
    h(ui.refs.bottombar) -
    h(ui.refs.hintBlock) -
    (showSteps ? 22 : 0) -
    (showSteps ? 28 : 14) -
    8;
  const availW = app.clientWidth - 16;

  // 3:4 竖版，宽度最多 400，高度不够时按高度反算宽度
  const w = Math.round(Math.max(140, Math.min(availW, 400, Math.max(140, availH) * 0.75)));
  const fh = Math.round(w / 0.75);

  frame.style.width = `${w}px`;
  frame.style.height = `${fh}px`;
}

/* ================= 视觉反馈 ================= */

/** 大号倒计时数字，每换一个数重播一次缩放动画 */
function showCountdown(n) {
  ui.refs.countdown.innerHTML = `<span>${n}</span>`;
  ui.refs.countdown.hidden = false;
}

function hideCountdown() {
  ui.refs.countdown.hidden = true;
}

/** 模拟快门闪光 */
function flashLand() {
  const el = ui.refs.flash;
  el.dataset.on = '0';
  void el.offsetWidth; // 强制回流，让动画能重新触发
  el.dataset.on = '1';
  setTimeout(() => {
    el.dataset.on = '0';
  }, 320);
}

/** ?debug=1 时实时显示摄像头与画质信息，方便按机型调阈值 */
function updateDebug(light) {
  if (!state.debug) return;
  const v = ui.refs.camera;
  ui.setDebug(
    [
      `mode    ${MODE}`,
      `state   ${state.phase}`,
      `video   ${v.videoWidth}x${v.videoHeight}`,
      `canvas  ${ui.refs.preview.width}x${ui.refs.preview.height}`,
      `screen  ${window.innerWidth}x${window.innerHeight}`,
      `app     ${ui.refs.app.clientWidth}x${ui.refs.app.clientHeight}`,
      `frame   ${Math.round(ui.refs.frameWrap.getBoundingClientRect().width)}x${Math.round(
        ui.refs.frameWrap.getBoundingClientRect().height,
      )}`,
      `light   ${light && light.sampled ? light.brightness : '-'}`,
      `sharp   ${light && light.sampled ? light.sharpness : '-'}`,
      `shots   ${state.shots.length}/${STEPS.length}`,
    ].join('\n'),
  );
}

/* ================= 单张拍摄 ================= */

/**
 * 拍一张
 * 1) 摆姿势：等光线正常并稳定 poseMinHoldMs
 * 2) 倒计时 3-2-1
 * 3) 抓帧并暂存
 */
async function shootOnce(step, index) {
  ui.renderSteps(STEPS, index, index);
  ui.setState('shooting');
  ui.setHintNow({ code: `pose-${step.key}`, text: step.text, level: 'info', sub: step.sub });
  ui.setAligned(false);

  // ---- 1. 摆姿势 ----
  const started = performance.now();
  let okSince = 0;

  while (performance.now() - started < CFG.poseMaxWaitMs) {
    if (state.aborted) return;

    const light = state.probe.sample(ui.refs.camera, performance.now());
    updateDebug(light);
    const lv = evaluateLight(light, TH);

    if (lv.ok) {
      ui.setAligned(true);
      if (!okSince) okSince = performance.now();
      if (performance.now() - okSince >= CFG.poseMinHoldMs) break;
    } else {
      okSince = 0;
      ui.setAligned(false);
      ui.setHint({ code: `pose-${step.key}-${lv.text}`, text: step.text, level: 'warn', sub: lv.text });
    }
    await sleep(180);
  }

  // ---- 2. 倒计时 ----
  for (let n = CFG.countdownFrom; n > 0; n--) {
    if (state.aborted) return;
    showCountdown(n);
    ui.setHintNow({ code: `cd-${step.key}-${n}`, text: step.text, level: 'ok', sub: '请保持姿势' });
    vib(10);
    await sleep(CFG.countdownGapMs);
  }
  hideCountdown();
  if (state.aborted) return;

  // ---- 3. 抓帧 ----
  ui.setState('capturing');
  try {
    const blob = await grabFrame(ui.refs.camera, {
      maxWidth: CONFIG.capture.maxWidth,
      quality: CONFIG.capture.quality,
      mirror: CONFIG.capture.mirror,
      aspect: CONFIG.capture.aspect,
    });
    const dataUrl = await blobToDataURL(blob);
    // WebSocket 里只传 base64 本体，mime 单独给，后端解码更省事
    state.shots.push({ step: step.key, base64: dataUrl.split(',')[1] || '', dataUrl });
  } catch (_) {
    // 抓帧失败时 shots 不会增加，由调用方兜底
  }

  flashLand();
  vib(30);
  ui.setState('shooting');
  ui.renderSteps(STEPS, -1, index + 1);
  await sleep(420);
}

/* ================= 发送 ================= */

/** 组装公共字段 */
function basePayload(extra) {
  return {
    mime: 'image/jpeg',
    employeeId: employeeId(),
    deviceInfo: navigator.userAgent,
    clientTime: new Date().toISOString(),
    ...extra,
  };
}

/**
 * 发一张图给后台（录入用）
 * ------------------------------------------------------------------
 * id 与姓名一并带上：id 相同即视为"重新录入"，后端会覆盖旧特征，
 * 避免同一个人被录成两条。id 为空时后端自动生成。
 */
function pushToServer(type, shot) {
  return request(
    basePayload({
      type,
      step: shot.step,
      image: shot.base64,
      id: employeeId(),
      name: employeeName(),
    }),
  );
}

/* ================= 识别 ================= */

async function runVerify() {
  const V = CONFIG.verify;
  // 采集上限 =（帧数 - 1）× 帧间隔。26 帧 × 400ms = 整整 10 秒
  const windowMs = (V.frames - 1) * V.intervalMs;
  const totalSec = Math.round(windowMs / 1000);

  // ---- 1. 提示转头，留一点反应时间 ----
  ui.setState('shooting');
  ui.setAligned(true);
  ui.setHintNow({
    code: 'turn',
    text: CONFIG.text.turnHint,
    level: 'ok',
    sub: CONFIG.text.turnSub,
  });
  vib(20);
  await sleep(V.tipDelayMs);
  if (state.aborted) return;

  // ---- 2. 采集：上限 10 秒，但转完就提前结束 ----
  // 主提示固定一句“请轻轻转头”，倒计时放到副标题。
  // 如果主提示每秒跳一个数字，用户会以为必须等到 0 才结束，反而去拖时间。
  const hint = (left) =>
    ui.setHintNow({
      code: `turn-${left}`,
      text: CONFIG.text.turnCounting,
      level: 'info',
      sub: CONFIG.text.turnCountingSub.replace('{n}', String(left)),
    });
  hint(totalSec);

  // enough 必须在 ticker 之前声明：提前结束后倒计时还有可能再跳一次，
  // 要让它看到 enough 就不再覆盖“已检测到转头”那句提示。
  let enough = false;

  let left = totalSec;
  const ticker = setInterval(() => {
    left -= 1;
    if (left <= 0 || enough) return;
    hint(left);
  }, 1000);

  // 探针累计状态：转过多少（maxAbs-minAbs）、当前是否回正
  const track = { maxAbs: 0, minAbs: Infinity, sawTurn: false, lastSeq: -1 };

  /**
   * 每拍成一帧就问一次后端“这一帧偏多少”，凑够“转出去又转回来”就立即停拍
   * ------------------------------------------------------------------
   * 判据与后端 FaceLivenessChecker 保持一致，只是回正要求更严（0.12 < 0.20）：
   * 提前结束时最后几帧都在回正范围内，后端不可能反手打回。
   *
   * 探针只影响“什么时候停”，不影响“能不能过”——最终判定权全在后端。
   * 探针全失败也没关系，退化成拍满 10 秒。
   */
  const onFrame = V.probe
    ? (idx, base64) => {
        probeFrame(base64).then((r) => {
          if (!r || enough) return;
          // 探针是并发的，可能后发的先回；只接受更新的帧，避免拿旧 yaw 误判
          if (idx <= track.lastSeq) return;
          track.lastSeq = idx;

          const abs = Math.abs(r.yawRatio);
          track.maxAbs = Math.max(track.maxAbs, abs);
          track.minAbs = Math.min(track.minAbs, abs);
          // 判的是变化量，和静止照片拿同一张图重复测时的 0 变化区分开
          if (track.maxAbs - track.minAbs >= V.turnThreshold) track.sawTurn = true;

          if (track.sawTurn && abs <= V.returnThreshold && idx + 1 >= V.probeMinFrames) {
            enough = true;
            // 立刻告诉用户为什么停了，否则“还剩 7 秒”突然消失会很迷
            ui.setHintNow({ code: 'turn-done', text: '已检测到转头', level: 'ok', sub: '正在识别' });
          }
        });
      }
    : null;

  let frames = [];
  try {
    frames = await grabBurst(ui.refs.camera, {
      count: V.frames,
      intervalMs: V.intervalMs,
      // 打卡帧数多，单帧压低一点控制整包体积；没配就回退到全局抓帧参数
      maxWidth: V.maxWidth || CONFIG.capture.maxWidth,
      quality: V.quality || CONFIG.capture.quality,
      mirror: CONFIG.capture.mirror,
      aspect: CONFIG.capture.aspect,
      onFrame,
      shouldStop: () => enough,
    });
  } catch (_) {
    /* 抓帧异常交由下面的帧数判断处理 */
  } finally {
    clearInterval(ticker);
  }

  flashLand();
  vib(30);

  // 复用 shots 结构：结果页要用 dataUrl 显示缩略图
  state.shots = frames;

  if (!frames.length) {
    endSession({ title: '没有拍到照片', sub: '请重试' });
    return;
  }

  // 拍完立刻关摄像头：省电、关掉指示灯，也避免等待结果时画面还在动
  stopCamera();

  ui.setState('submitting');
  ui.setHintNow({ code: 'verify', text: '正在识别', level: 'info', sub: '请稍候' });
  ui.showLoading('正在识别');

  try {
    const res = await request(
      basePayload({
        type: 'verify',
        frames: frames.map((f) => f.base64),
      }),
    );
    ui.hideLoading();
    if (state.aborted) return;

    if (res.ok) finishSession(res);
    else endSession({ title: '打卡未通过', sub: res.message });
  } catch (err) {
    if (state.aborted) return;
    endSession({ title: '网络异常', sub: (err && err.message) || '请检查网络后重试' });
  }
}

/* ================= 录入 ================= */

async function runEnroll() {
  for (let i = 0; i < STEPS.length; i++) {
    const step = STEPS[i];
    let retried = 0;

    for (;;) {
      if (state.aborted) return;

      await shootOnce(step, i);
      if (state.aborted) return;

      const shot = state.shots[state.shots.length - 1];
      if (!shot) {
        endSession({ title: '没有拍到照片', sub: '请重试' });
        return;
      }

      ui.setState('submitting');
      ui.setHintNow({ code: `check-${step.key}`, text: '正在校验', level: 'info', sub: '请稍候' });
      ui.showLoading('正在校验照片');

      let res;
      try {
        res = await pushToServer('enroll', shot);
      } catch (err) {
        ui.hideLoading();
        if (state.aborted) return;
        endSession({ title: '网络异常', sub: (err && err.message) || '请检查网络后重试' });
        return;
      }

      ui.hideLoading();
      if (state.aborted) return;

      // 后台判定通过（正面 / 角度够），进入下一张
      if (res.ok) break;

      // 不合格：丢掉这一张，重拍同一步
      state.shots.pop();
      retried += 1;
      if (retried > CFG.stepRetry) {
        endSession({ title: '采集未通过', sub: res.message });
        return;
      }

      ui.setState('shooting');
      ui.setHintNow({
        code: `retry-${step.key}-${retried}`,
        text: res.message || '照片不合格',
        level: 'warn',
        sub: `请重新拍摄（${retried}/${CFG.stepRetry}）`,
      });
      ui.shake();
      ui.setAligned(false);
      await sleep(1000);
    }

    // 这一步过了，提前把下一步的提示亮出来
    const next = STEPS[i + 1];
    if (next && !state.aborted) {
      ui.setHintNow({ code: `next-${next.key}`, text: next.text, level: 'ok', sub: '请准备' });
      await sleep(700);
    }
  }

  // 三张都过了，收尾
  stopCamera();
  finishSession({ ok: true, message: '人脸采集完成' });
}

/* ================= 会话 ================= */

async function runSession() {
  if (state.busy) return;

  state.busy = true;
  state.aborted = false;
  state.attempts += 1;
  state.shots = [];
  state.phase = 'preparing';
  state.probe.invalidate();

  ui.hideResult();
  ui.renderSteps(STEPS, -1, 0);
  ui.setState('preparing');
  ui.setAligned(false);
  ui.setStartButton('启动中…', { disabled: true });
  ui.setHintNow({
    code: 'prepare',
    text: '正在启动摄像头',
    level: 'info',
    sub: '请在弹窗中允许使用摄像头',
  });

  try {
    state.stream = await openCamera(ui.refs.camera, {
      facingMode: CONFIG.camera.facingMode,
      aspectRatio: CONFIG.camera.aspectRatio,
      idealWidth: CONFIG.camera.idealWidth,
      idealHeight: CONFIG.camera.idealHeight,
    });

    // 画面全部交给 canvas 绘制，只画进取景框那一块，其余靠遮罩盖黑
    state.preview = createPreview(ui.refs.camera, ui.refs.preview, ui.refs.frameWrap, () => {
      // canvas 画不出视频帧时（极少数内核），降级为直接显示 video
      ui.refs.app.dataset.canvas = 'off';
    });
    state.preview.start();

    await sleep(320);
    updateDebug(state.probe.sample(ui.refs.camera, performance.now()));

    state.phase = 'shooting';
    ui.setState('shooting');
    ui.setStartButton('拍摄中…', { disabled: true });

    if (MODE === 'enroll') await runEnroll();
    else await runVerify();
  } catch (err) {
    if (!state.aborted) {
      endSession({ title: '摄像头无法使用', sub: (err && err.message) || CAMERA_MESSAGE.UNKNOWN });
    }
  } finally {
    state.busy = false;
  }
}

/* ================= 结果 ================= */

function finishSession(res) {
  stopCamera();
  state.phase = 'success';

  vib([18, 60, 18]);
  ui.hideLoading();
  ui.setState('success');
  ui.setAligned(true);
  ui.setStartButton(startLabel(), { disabled: false });
  ui.setHintNow({
    code: 'ok',
    text: MODE === 'enroll' ? '录入完成' : '打卡成功',
    level: 'ok',
    sub: '',
  });

  state.onPrimary = closePage;
  state.onSecondary = restart;

  ui.showResult({
    variant: 'success',
    title: MODE === 'enroll' ? '人脸录入完成' : '打卡成功',
    sub: res.message || '',
    photoUrl: state.shots[0] && state.shots[0].dataUrl,
    meta: buildMeta(res),
    primaryLabel: '完成',
    secondaryLabel: MODE === 'enroll' ? '重新录入' : '重新识别',
    showRetry: true,
  });
  reportResult(true, res);
}

function buildMeta(res) {
  const meta = [];

  if (res.name) meta.push(['姓名', res.name]);

  if (res.score !== null && res.score !== undefined) {
    const n = Number(res.score);
    meta.push(['相似度', Number.isFinite(n) && n <= 1 ? `${(n * 100).toFixed(1)}%` : String(res.score)]);
  }

  const t = res.time || (MODE === 'verify' ? new Date() : null);
  if (t) meta.push(['时间', formatTime(t)]);

  if (MODE === 'enroll') meta.push(['采集张数', `${state.shots.length} 张`]);

  return meta;
}

function formatTime(v) {
  const d = new Date(v);
  if (Number.isNaN(d.getTime())) return String(v);
  const p = (n) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}:${p(d.getSeconds())}`;
}

function endSession({ title, sub }) {
  stopCamera();
  state.busy = false;
  state.phase = 'fail';

  hideCountdown();
  ui.hideLoading();
  ui.setState('fail');
  ui.setAligned(false);
  ui.setStartButton(startLabel(), { disabled: false });
  ui.setHintNow({ code: `end-${title}`, text: title, level: 'error', sub });
  ui.shake();

  const canRetry = state.attempts <= CFG.allowRetry;
  state.onPrimary = canRetry ? restart : closePage;
  state.onSecondary = closePage;

  ui.showResult({
    variant: 'fail',
    title,
    sub,
    primaryLabel: canRetry ? '重试' : '退出',
    secondaryLabel: canRetry ? '退出' : '',
    showRetry: canRetry,
  });
  reportResult(false, { title, sub });
}

/* ================= 重置 / 退出 ================= */

function teardown() {
  state.aborted = true;
  hideCountdown();
  stopCamera();
  state.shots = [];
  state.busy = false;
  ui.hideLoading();
  ui.setAligned(false);
}

function restart() {
  ui.hideResult();
  teardown();
  state.aborted = false;
  runSession();
}

function resetIdle() {
  teardown();
  state.aborted = false;
  state.attempts = 0;
  state.phase = 'idle';
  ui.setState('idle');
  ui.renderSteps(STEPS, -1, 0);
  ui.setStartButton(startLabel(), { disabled: false });
  ui.setHintNow({ code: 'idle', text: CONFIG.text.idleHint, level: 'info', sub: CONFIG.text.idleSub });
}

function closePage() {
  teardown();
  closeSocket();

  // 交给宿主关页面：web-view 里本页只有一条历史记录，
  // history.back() 是空操作，自己退不出去
  if (sendClose()) return;

  if (history.length > 1) {
    history.back();
    return;
  }
  resetIdle();
}

/**
 * 把一次会话的结果推给宿主
 * ------------------------------------------------------------------
 * 成功、失败都推。失败也推是必须的：宿主得知道“这次没过”，才能提示
 * 重试或退回登录页；否则那边什么都收不到，会一直停在等待状态。
 *
 * data 原样展开，不做裁剪。成功时是后端 verify / enroll 的整个返回
 * （userId、name、score、secondScore、gap、gallerySize、time 等），
 * 失败时是 {title, sub}。宿主按字段名自己取，后端以后加字段这里不用改。
 */
function reportResult(ok, data) {
  sendResult({ mode: MODE, ok, ...data });
}

function startLabel() {
  return MODE === 'enroll' ? CONFIG.text.startEnroll : CONFIG.text.startVerify;
}

/* ================= 启动 ================= */

function bindEvents() {
  ui.refs.btnStart.addEventListener('click', () => {
    if (state.phase === 'idle') runSession();
    else restart();
  });
  ui.refs.btnDone.addEventListener('click', () => state.onPrimary && state.onPrimary());
  ui.refs.btnRetry.addEventListener('click', () => state.onSecondary && state.onSecondary());
  ui.refs.btnBack.addEventListener('click', closePage);

  // 切后台再回来时，部分机型会暂停视频流
  document.addEventListener('visibilitychange', () => {
    const video = ui.refs.camera;
    if (!document.hidden && state.stream && video && video.paused) {
      video.play().catch(() => {});
    }
  });

  // 地址栏收起/展开、旋转屏都要重算可视区高度、取景框和画布
  const onResize = () => {
    syncViewportHeight();
    layoutFrame();
    if (state.preview) state.preview.resize();
  };
  window.addEventListener('resize', onResize);
  window.addEventListener('orientationchange', onResize);
}

function boot() {
  syncViewportHeight();

  const title = MODE === 'enroll' ? CONFIG.text.titleEnroll : CONFIG.text.titleVerify;
  document.title = title;
  if (ui.refs.title) ui.refs.title.textContent = title;
  if (ui.refs.tips) ui.refs.tips.textContent = CONFIG.text.tip;

  // 识别只有一步，CSS 里用它把进度点那一行隐藏掉，给取景框腾高度
  ui.refs.app.dataset.mode = MODE;

  // 取景框尺寸要等 data-mode 生效后再算，失败的话下一帧再试一次
  layoutFrame();
  requestAnimationFrame(layoutFrame);

  ui.setState('idle');
  ui.setStartButton(startLabel(), { disabled: false });
  ui.setHintNow({ code: 'idle', text: CONFIG.text.idleHint, level: 'info', sub: CONFIG.text.idleSub });
  ui.renderSteps(STEPS, -1, 0);

  if (params.get('debug') === '1') {
    state.debug = ui.toggleDebug(true);
    ui.setDebug('等待摄像头启动…');
  }

  // 非安全上下文 / 不支持摄像头，直接给结论，不让用户白点
  if (!isSecureContextOk() || !isCameraSupported()) {
    ui.setStartButton('无法使用', { disabled: true });
    ui.setHintNow({
      code: 'unsupported',
      text: '当前环境无法调用摄像头',
      level: 'error',
      sub: isSecureContextOk() ? '请用系统浏览器打开本页面' : '请通过 HTTPS 地址访问',
    });
    return;
  }

  bindEvents();
}

boot();

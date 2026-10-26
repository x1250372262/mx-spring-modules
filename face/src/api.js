/**
 * 后端接口（HTTP）
 * ------------------------------------------------------------------
 * 原来这里是 WebSocket，现在改成一次性请求-响应：
 *   一次打卡 = 一次 POST，用完即走。
 *
 * 为什么 HTTP 够用：
 *   100 人 × 每天 2 次 ≈ 200 请求/天，集中在早晚各半小时，平均 0.1 QPS。
 *   这个量级下单开长连接没有任何收益，反而要额外维护重连、心跳、
 *   以及 Nginx 的 Upgrade 头与超时配置。
 *
 * 前端 → 后端（JSON body）
 *   录入：{ type:'enroll', id, name, step, mime, image }
 *   打卡：{ type:'verify', frames:[base64...], mime, employeeId }
 *
 * 后端 → 前端（MxResult 结构）
 *   { code:'00000', msg:'操作成功', data:{ message, name, score, time, ... } }
 *   失败时 code 非 '00000'，data 直接是提示语字符串（MxResult.failData）
 */

import { CONFIG } from '../config.js';

/** 目标地址：base 留空时走同源 /mx/demo（dev-server.js 与 Nginx 都把 /mx 转发到后端） */
function endpoint(type) {
  const base = (CONFIG.api.base || '').replace(/\/+$/, '');
  const prefix = base || '/mx/demo';
  const path =
    type === 'verify'
      ? CONFIG.api.verifyPath
      : type === 'probe'
        ? CONFIG.api.probePath
        : CONFIG.api.enrollPath;
  return prefix + path;
}

/**
 * 把后端返回整理成统一结构
 * ------------------------------------------------------------------
 * 注意 code 是字符串 '00000'，不是数字 0——直接拿 [0, 200] 判断会全部失败。
 */
function normalize(json) {
  const body = json || {};
  const data = body.data && typeof body.data === 'object' ? body.data : {};
  // 失败时后端把提示语直接塞在 data 里（MxResult.failData("...")）
  const failText = typeof body.data === 'string' ? body.data : '';

  const ok =
    body.code === '00000' ||
    body.code === 0 ||
    body.code === '0' ||
    body.code === 200 ||
    body.code === '200' ||
    body.ok === true ||
    body.success === true;

  return {
    ok,
    message: String(data.message || failText || body.msg || (ok ? '' : '未通过，请重试')),
    next: data.next || null,
    front: data.front,
    name: data.name || null,
    score: data.score === undefined ? null : data.score,
    time: data.time || null,
    raw: body,
  };
}

/** mock：不连服务，按约定造一个结果（config.api.mock = true 时生效） */
function mockReply(payload) {
  const q = new URLSearchParams(location.search);
  const failAt = q.get('mockFail');

  return new Promise((resolve) => {
    setTimeout(() => {
      if (payload.type === 'enroll') {
        if (failAt === 'enroll') {
          resolve({ ok: false, message: '未检测到正面人脸，请正对屏幕', raw: { mock: true } });
          return;
        }
        resolve({ ok: true, message: '已采集', raw: { mock: true } });
        return;
      }

      if (failAt === '1' || failAt === 'verify') {
        resolve({ ok: false, message: '人脸比对未通过，请重试', raw: { mock: true } });
        return;
      }
      resolve({
        ok: true,
        message: '打卡成功',
        name: q.get('mockName') || '张*明',
        score: Number(q.get('mockScore') || 0.78),
        time: new Date().toISOString(),
        raw: { mock: true },
      });
    }, 900);
  });
}

/**
 * 发一次请求并等待结果
 *
 * @param {object} payload 见文件头部的消息格式
 * @returns {Promise<{ok:boolean,message:string,name?:string,score?:number,time?:string}>}
 */
export async function request(payload, { timeout = CONFIG.api.timeout } = {}) {
  if (CONFIG.api.mock) return mockReply(payload);

  const controller = typeof AbortController === 'function' ? new AbortController() : null;
  const timer = controller ? setTimeout(() => controller.abort(), timeout) : null;

  try {
    const res = await fetch(endpoint(payload.type), {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
      signal: controller ? controller.signal : undefined,
    });

    if (!res.ok) {
      // 413 是连拍的 8 帧总量超了网关限制，单独给个能看懂的提示
      throw new Error(res.status === 413 ? '照片太大，请重试' : `服务异常（${res.status}）`);
    }
    return normalize(await res.json());
  } catch (err) {
    if (err && err.name === 'AbortError') {
      throw new Error('等待结果超时，请重试');
    }
    throw err;
  } finally {
    if (timer) clearTimeout(timer);
  }
}

/** 兼容旧调用：HTTP 没有长连接需要关闭 */
export function close() {
  /* noop */
}

/**
 * 单帧姿态探测
 * ------------------------------------------------------------------
 * 采集期间每拍一帧问一次：“这一帧有人吗？偏了多少？”
 * 前端靠它自己判断“转出去再转回来”是否已完成，完成就立即停止采集。
 *
 * 失败一律返回 null，由调用方当作“这帧没测到”忽略：
 * 探针只是体验优化，网络抖一下就误停采集反而更糟。
 *
 * 故意不走 request()：那边会生成完整结果对象、带 20 秒超时，
 * 对每 400ms 一次的高频短请求来说太重，而且失败会抛异常。
 *
 * @param {string} base64 单帧图像（不含 dataURL 前缀）
 * @returns {Promise<{yawRatio:number}|null>}
 */
export async function probeFrame(base64) {
  if (!base64) return null;

  try {
    const res = await fetch(endpoint('probe'), {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ image: base64 }),
    });
    if (!res.ok) return null;

    const body = await res.json();
    const data = body && body.data;
    // 没检测到人脸时后端返回 {faceFound:false}，当成“这帧无效”
    if (!data || typeof data !== 'object' || data.faceFound !== true) return null;

    const yaw = Number(data.yawRatio);
    return { yawRatio: Number.isFinite(yaw) ? yaw : 0 };
  } catch (_) {
    return null;
  }
}

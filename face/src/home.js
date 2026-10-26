/**
 * 首页 · 入口逻辑
 * ------------------------------------------------------------------
 * 只做两件事：把工号/姓名带进录入页，或者直接跳到打卡页。
 *
 * 为什么要单独一页：
 *   打卡页原来直接就是根路径，手机上分不清“录入”和“打卡”分别该开哪个链接。
 *   拆成「首页 → 功能页」后，根路径始终是入口，功能页统一是 app.html，
 *   用 ?mode=enroll / ?mode=verify 区分，返回按钮也能自然回到首页。
 *
 * 工号/姓名只对录入有意义（录入时工号就是主键、姓名必填）；
 * 打卡是全库 1:N 比对，不需要这两个参数，填了就顺手带上，不填也能打。
 */

const STORE_KEY = 'mx-face-profile';

const idEl = document.getElementById('employeeId');
const nameEl = document.getElementById('employeeName');
const tipEl = document.getElementById('homeTip');
const btnEnroll = document.getElementById('btnEnroll');
const btnVerify = document.getElementById('btnVerify');

const DEFAULT_TIP = tipEl.textContent;

/* ---------- 记住上次填过的人，省得每次重输 ---------- */

try {
  const saved = JSON.parse(localStorage.getItem(STORE_KEY) || '{}');
  if (saved.id) idEl.value = saved.id;
  if (saved.name) nameEl.value = saved.name;
} catch (_) {
  /* 隐私模式 / 存储被禁用时忽略，不影响使用 */
}

function remember() {
  try {
    localStorage.setItem(
      STORE_KEY,
      JSON.stringify({ id: idEl.value.trim(), name: nameEl.value.trim() }),
    );
  } catch (_) {
    /* 同上 */
  }
}

/* ---------- 提示 ---------- */

let tipTimer = 0;

/** 底部提示临时切一句提醒，几秒后自动还原 */
function flashTip(text) {
  clearTimeout(tipTimer);
  tipEl.textContent = text;
  tipEl.classList.add('is-warn');
  tipTimer = setTimeout(() => {
    tipEl.textContent = DEFAULT_TIP;
    tipEl.classList.remove('is-warn');
  }, 2600);
}

/** 标红并抖一下，同时把焦点给过去 */
function markError(el, text) {
  el.classList.remove('is-error');
  void el.offsetWidth; // 强制回流，动画才能重放
  el.classList.add('is-error');
  el.focus();
  flashTip(text);
  setTimeout(() => el.classList.remove('is-error'), 900);
}

/* ---------- 跳转 ---------- */

function goto(mode) {
  const id = idEl.value.trim();
  const name = nameEl.value.trim();

  const q = new URLSearchParams({ mode });
  if (id) q.set('employeeId', id);
  if (name) q.set('name', name);

  location.href = `./app.html?${q.toString()}`;
}

btnEnroll.addEventListener('click', () => {
  const id = idEl.value.trim();
  const name = nameEl.value.trim();

  // 后端 enroll 里姓名是必填的（为空直接打回），这里先挡掉，别让用户白跑一趟
  if (!name) {
    markError(nameEl, '请先填写姓名');
    return;
  }
  // 工号是录入的主键：不填后端会随机生成一个，同一个人每录一次就多一条记录
  if (!id) {
    markError(idEl, '请先填写工号');
    return;
  }

  remember();
  goto('enroll');
});

btnVerify.addEventListener('click', () => {
  remember();
  goto('verify');
});

// 手机上回车键默认会提交表单，这里没有 form，手动绑一下更顺手
[nameEl, idEl].forEach((el) => {
  el.addEventListener('keydown', (e) => {
    if (e.key !== 'Enter') return;
    e.preventDefault();
    (el === idEl ? nameEl : btnEnroll).focus();
  });
});

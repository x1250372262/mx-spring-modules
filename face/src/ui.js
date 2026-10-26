/**
 * 视图层
 * ------------------------------------------------------------------
 * 只做"把状态画到屏幕上"，不包含任何业务判断。
 * 所有 DOM 引用集中在 refs，main.js 通过 ui.xxx() 调用。
 */

const HINT_SWITCH_DELAY = 400; // 同一文案最少展示时长，防止帧间抖动

export function createUI() {
  const $ = (id) => document.getElementById(id);

  const refs = {
    app: $('app'),
    camera: $('camera'),
    preview: $('preview'),
    stage: document.querySelector('.stage'),
    topbar: document.querySelector('.topbar'),
    bottombar: document.querySelector('.bottombar'),
    hintBlock: document.querySelector('.hint-block'),
    title: $('title'),
    frameWrap: $('frameWrap'),
    countdown: $('countdown'),
    flash: $('flash'),
    hint: $('hint'),
    subhint: $('subhint'),
    steps: $('steps'),
    btnStart: $('btnStart'),
    btnBack: $('btnBack'),
    btnDebug: $('btnDebug'),
    tips: $('tips'),
    loadingOverlay: $('loadingOverlay'),
    loadingText: $('loadingText'),
    resultOverlay: $('resultOverlay'),
    resultCard: $('resultCard'),
    resultIcon: $('resultIcon'),
    resultTitle: $('resultTitle'),
    resultSub: $('resultSub'),
    resultPhoto: $('resultPhoto'),
    resultImg: $('resultImg'),
    resultMeta: $('resultMeta'),
    btnRetry: $('btnRetry'),
    btnDone: $('btnDone'),
    debugPanel: $('debugPanel'),
    debugText: $('debugText'),
  };

  // ---- 文案节流状态 ----
  let shownCode = null;
  let shownAt = 0;

  function applyHint({ text, level, sub }) {
    refs.hint.textContent = text;
    refs.hint.dataset.level = level || 'info';
    if (sub !== undefined) refs.subhint.textContent = sub;
  }

  const ui = {
    refs,

    setState(state) {
      refs.app.dataset.state = state;
    },

    setAligned(on) {
      refs.app.dataset.aligned = on ? '1' : '0';
    },

    /**
     * 设置主提示文案
     * 采用"最小展示时长"节流：任何一条文案至少显示 400ms，
     * 到期后立刻跟随最新状态，既能防抖又不会卡在旧文案上。
     * @param {object} p
     * @param {string} p.code   文案标识，用于判断是否真的换了提示
     * @param {string} p.text
     * @param {'info'|'ok'|'warn'|'error'} [p.level]
     * @param {string} [p.sub]   传 undefined 表示保持副标题不变
     */
    setHint(p) {
      const code = p.code || p.text;
      const now = performance.now();

      if (code === shownCode) {
        if (p.sub !== undefined) refs.subhint.textContent = p.sub;
        return;
      }

      if (now - shownAt < HINT_SWITCH_DELAY) return;

      shownCode = code;
      shownAt = now;
      applyHint(p);
    },

    /** 立即生效，不参与节流（用于确定性的阶段切换文案） */
    setHintNow(p) {
      shownCode = p.code || p.text;
      shownAt = performance.now();
      applyHint(p);
    },

    shake() {
      refs.app.dataset.shake = '1';
      setTimeout(() => {
        refs.app.dataset.shake = '0';
      }, 460);
    },

    /** 渲染动作进度点 */
    renderSteps(actions, activeIndex, doneCount) {
      if (!actions || !actions.length) {
        refs.steps.innerHTML = '';
        return;
      }
      while (refs.steps.children.length > actions.length) {
        refs.steps.removeChild(refs.steps.lastElementChild);
      }
      while (refs.steps.children.length < actions.length) {
        refs.steps.appendChild(document.createElement('li'));
      }
      actions.forEach((action, i) => {
        const li = refs.steps.children[i];
        const st = i < doneCount ? 'done' : i === activeIndex ? 'active' : 'pending';
        if (li.dataset.state !== st) li.dataset.state = st;
        li.title = action.text;
        li.setAttribute('aria-label', action.text);
      });
    },

    setStartButton(label, { disabled = false, hidden = false } = {}) {
      refs.btnStart.textContent = label;
      refs.btnStart.disabled = disabled;
      refs.btnStart.hidden = hidden;
    },

    // ---------- 加载层 ----------
    showLoading(text) {
      refs.loadingText.textContent = text || '正在处理';
      refs.loadingOverlay.hidden = false;
    },

    hideLoading() {
      refs.loadingOverlay.hidden = true;
    },

    // ---------- 结果层 ----------
    showResult({ variant = 'success', title, sub, photoUrl, meta = [], primaryLabel = '完成', secondaryLabel = '重新识别', showRetry = true }) {
      refs.resultCard.dataset.result = variant;
      refs.resultTitle.textContent = title;
      refs.resultSub.textContent = sub || '';

      refs.resultIcon.innerHTML =
        variant === 'success'
          ? '<svg viewBox="0 0 24 24" width="34" height="34"><path d="M4 12.5 9.5 18 20 6.5" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"/></svg>'
          : '<svg viewBox="0 0 24 24" width="34" height="34"><path d="M6.5 6.5l11 11m0-11l-11 11" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round"/></svg>';

      if (photoUrl) {
        refs.resultImg.src = photoUrl;
        refs.resultPhoto.hidden = false;
      } else {
        refs.resultImg.removeAttribute('src');
        refs.resultPhoto.hidden = true;
      }

      refs.resultMeta.innerHTML = '';
      meta.forEach(([k, v]) => {
        const dt = document.createElement('dt');
        dt.textContent = k;
        const dd = document.createElement('dd');
        dd.textContent = v;
        refs.resultMeta.append(dt, dd);
      });

      refs.btnDone.textContent = primaryLabel;
      refs.btnRetry.textContent = secondaryLabel || '退出';
      refs.btnRetry.hidden = !showRetry;
      refs.resultOverlay.hidden = false;
    },

    hideResult() {
      refs.resultOverlay.hidden = true;
    },

    // ---------- 调试 ----------
    toggleDebug(force) {
      const next = force === undefined ? refs.debugPanel.hidden : force;
      refs.debugPanel.hidden = !next;
      refs.btnDebug.hidden = !next;
      return next;
    },

    setDebug(text) {
      if (!refs.debugPanel.hidden) refs.debugText.textContent = text;
    },
  };

  return ui;
}

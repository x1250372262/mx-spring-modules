/**
 * 与宿主（uni-app 的 <web-view>）通信
 * ------------------------------------------------------------------
 * 本页面被 uni-app 的 <web-view> 打开时，宿主是一个独立窗口，
 * 不是 iframe。原来那套 window.parent.postMessage 只在 iframe 下成立，
 * 在这里 window.parent === window，条件直接为假，消息一条都发不出去。
 *
 * App 端必须走 plus 的原生通道，把消息递到 uni 的 service 层。
 * 消息格式照搬 uni 官方 uni.webview.js 的 App 端实现：
 *
 *   plus.webview.postMessageToUniNView({
 *     type: 'WEB_INVOKE_APPSERVICE',
 *     args: {
 *       data: { options, name: 'postMessage', arg: <要传的数据> },
 *       webviewIds: [<父 webview 的 id>]
 *     }
 *   }, '__uniapp__service')
 *
 * 宿主侧 <web-view @message> 收到的 e.detail.data 是个数组，
 * 每次 post 追加一条，元素就是上面的 arg。
 *
 * webviewIds 不能省：uni-app 靠它把消息路由到对应的 web-view 组件，
 * 少了或者给错了，消息会被静默丢弃，宿主那边一声不响，很难排查。
 *
 * 这里没有引入 uni.webview.js 那个 SDK：整份文件一百多行，而我们
 * 只用得到 App 端这一个分支，自己写二十行更省事，也免得往仓库里
 * 塞一个每次升级都要重新拷的第三方文件。
 */

/** uni 侧约定的 service 通道名 */
const SERVICE = '__uniapp__service';

/** 统一的消息名，宿主按这个判断是不是自己关心的消息 */
const CHANNEL = 'MX_FACE';

/**
 * 组装消息体
 * name 必须是 'postMessage'，uni 的 web-view 组件只认这一个
 */
function buildMessage(payload) {
  return {
    options: { timestamp: Date.now() },
    name: 'postMessage',
    arg: payload,
  };
}

/**
 * 当前页面所在 webview 的父级 id
 * ------------------------------------------------------------------
 * <web-view> 里的页面，parent 就是 uni-app 那个页面所在的 webview。
 * parent 拿不到时（少数情况下页面被别的 webview 直接当入口加载）
 * 退回自己的 id，反正总得给 uni 一个值，给空了消息必然丢。
 */
function parentWebviewIds() {
  const current = window.plus.webview.currentWebview();
  if (!current) return [];
  const parent = current.parent();
  return [parent ? parent.id : current.id];
}

/**
 * 发一条消息给宿主
 * @param {object} payload 任意可 JSON 序列化的对象
 * @returns {boolean} 是否找到了可用通道。
 *   返回 false 说明当前是浏览器直接打开、没有宿主，属于正常调试场景，不用当错误处理。
 */
export function post(payload) {
  const message = buildMessage(payload);

  // ---- App 端：透过 plus 送到 uni 的 service 层 ----
  if (window.plus && window.plus.webview && window.plus.webview.currentWebview) {
    const webviewIds = parentWebviewIds();

    // service 已就绪走标准通道；
    // 没就绪（极早期）退到 launch webview 里直接调 subscribeHandler，和 SDK 的兜底一致
    if (window.plus.webview.getWebviewById(SERVICE)) {
      window.plus.webview.postMessageToUniNView(
        { type: 'WEB_INVOKE_APPSERVICE', args: { data: message, webviewIds } },
        SERVICE,
      );
    } else {
      window.plus.webview.getLaunchWebview().evalJS(
        `UniPlusBridge.subscribeHandler("WEB_INVOKE_APPSERVICE",${JSON.stringify(message)},${JSON.stringify(
          webviewIds,
        )});`,
      );
    }
    return true;
  }

  // ---- H5 / iframe：宿主编译成 H5 时，web-view 是个 iframe ----
  if (window.parent && window.parent !== window) {
    window.parent.postMessage({ type: 'WEB_INVOKE_APPSERVICE', data: message, pageId: '' }, '*');
    return true;
  }

  // ---- 浏览器里直接打开：没有宿主 ----
  return false;
}

/**
 * 推送一次验证结果（成功、失败都推）
 * ------------------------------------------------------------------
 * payload 原样透传后端 / 前端已有的字段，不做裁剪：
 * 成功时带 userId、name、score、secondScore、gap、gallerySize、time、message；
 * 失败时带 title、sub。宿主想用哪个用哪个，后续加字段也不用改这里。
 *
 * @param {object} payload { mode, ok, ... }
 */
export function sendResult(payload) {
  return post({ channel: CHANNEL, type: 'FACE_RESULT', payload });
}

/**
 * 请求宿主关掉当前页面
 * ------------------------------------------------------------------
 * web-view 里本页面只有一条历史记录，history.back() 是空操作，
 * 所以"完成"按钮必须交给宿主 navigateBack，自己退不出去。
 */
export function sendClose() {
  return post({ channel: CHANNEL, type: 'FACE_CLOSE' });
}

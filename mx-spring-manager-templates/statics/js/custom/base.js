const LOGIN_VIEW = "/security/login_view.html";
var editors = {};
const version = 2;

const ERROR_MSG = {
    NO_LOGIN: "请登录后进行操作",
    INVALID_PARAMETERS: "参数异常",
    NO_BLANK: "此项不能为空",
    SUCCESS: "操作成功~",
    FAIL: "操作失败"
}

const REQUEST_METHOD = {
    GET: "GET",
    POST: "POST"
}

$(document).ready(function() {
    // 选中所有 class 为 .modal 的元素，统一设置 backdrop 和 keyboard 属性
    $('.modal').modal({
        backdrop: 'static', // 点击遮罩层不关闭
        keyboard: false     // 按 ESC 键不关闭
    });
});

function openParentModal(dom) {
    // 获取父页面的 modal 元素
    const modal = parent.document.querySelector(dom);
    if (modal) {
        // 触发 Bootstrap 5 的 Modal
        const modalInstance = new parent.bootstrap.Modal(modal);
        modalInstance.show();
    } else {
        var info = '未找到父页面的{}元素';
        info = info.replace(/\{\}/, dom);
        // console.error(info);
    }
}

function openModal(dom) {
    // 获取父页面的 modal 元素
    const modal = document.querySelector(dom);
    if (modal) {
        // 触发 Bootstrap 5 的 Modal
        const modalInstance = new bootstrap.Modal(modal);
        modalInstance.show();
    } else {
        var info = '未找到父页面的{}元素';
        info = info.replace(/\{\}/, dom);
        // console.error(info);
    }
}

// 格式化函数
function formatDecimal(input, digits) {
    let val = input.value;
    if (!val) return;
    let num = parseFloat(val);
    if (!isNaN(num)) {
        input.value = digits === 0 ? Math.round(num) : num.toFixed(digits);
    } else {
        input.value = '';
    }
}

document.addEventListener('DOMContentLoaded', () => {
    // 全局监听keydown事件
    document.addEventListener('keydown', (e) => {
        // 检测是否为Enter键且目标为可输入元素
        if (e.key === 'Enter' &&
            (e.target.tagName === 'INPUT' ||
                e.target.tagName === 'TEXTAREA' ||
                e.target.isContentEditable)) {

            // 特殊处理：允许textarea换行
            if (e.target.tagName === 'TEXTAREA' && !e.shiftKey) {
                // e.preventDefault();
                return;
            }

            // 阻止默认提交行为
            e.preventDefault();

            // 可选：触发自定义逻辑
            console.log('Enter pressed on:', e.target);

            // 模拟Tab键切换焦点
            if (e.target.form) {
                const form = e.target.form;
                const index = Array.from(form.elements).indexOf(e.target);
                const nextElement = form.elements[index + 1];

                if (nextElement) {
                    nextElement.focus();
                }
            }
        }
    }, true); // 使用捕获阶段确保优先级
});

/**
 * 重量转换：克(g) 转 千克(kg)，并保留两位小数
 * @param {Number|String} grams - 以克为单位的重量
 * @returns {String} - 转换后保留两位小数的千克字符串，异常或空值返回 '0.00'`
 */
function formatGramToKg(grams) {
    const num = Number(grams);
    // 处理 null, undefined, 或非数字的情况
    if (isNaN(num)) {
        return '0.00';
    }
    // 除以1000并保留两位小数
    return (num / 1000).toFixed(2);
}

/**
 * 保留两位小数
 * @param grams
 */
function formatNum(grams) {
    const num = Number(grams);
    if (isNaN(num)) {
        return '0.00';
    }
    return num.toFixed(2);
}
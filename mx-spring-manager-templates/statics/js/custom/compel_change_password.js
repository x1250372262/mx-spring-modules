const COMPEL_CHANGE_KEY = "mxCompelChangePasswordKey";
var changePasswordLayer;

function getCurrentLoginId() {
    const userInfo = $.trim(User.get())
    var id = "";
    if (userInfo !== undefined && userInfo !== null && userInfo.length > 0) {
        let arrData = (typeof userInfo == 'object') ? userInfo : JSON.parse(userInfo);
        id = arrData.id;
    }
    if (!id) {
        return null;
    }
    return id;
}

function showPasswordChange() {
    let key = Store.get(COMPEL_CHANGE_KEY);
    var id = getCurrentLoginId();
    //没有锁
    if (key === undefined || key === null) {
        Store.set(COMPEL_CHANGE_KEY, id);
    } else {
        if (id !== key) {
            Store.set(COMPEL_CHANGE_KEY, id);
        }
    }
    changePasswordLayer = layer.open({
        type: 1,
        title: false, // 禁用标题栏
        closeBtn: false, // 禁用默认关闭按钮
        area: ['100%', '100%'],
        scrollbar: false, // 暂时屏蔽浏览器滚动条
        anim: -1, // 禁用弹出动画
        isOutAnim: false, // 禁用关闭动画
        resize: false,  // 禁用右下角拉伸尺寸
        id: 'ID-layer-demo-inst',
        skin: 'class-demo-layer-lockscreen', // className
        content: $(".compelChangePassword"),
        success: function (layero, index) {

        }
    });
}

$(function () {

    $("#compel_change_password").click(function () {
        Validator.builder()
            .dom($("#compelChangePasswordForm"))
            .customValidate(customValidate)
            .customSubmit(function (e) {
                if (!e) {
                    return false;
                }
                var data = Form.getValues($("#compelChangePasswordForm"))
                data.mode = "update";
                Request.builder()
                    .url(ADMIN_UPDATE_PASSWORD)
                    .data(data)
                    .isToken(true)
                    .callback(function (e) {
                        if (e.code === "00000") {
                            LayerUtil.successMsg(ERROR_MSG.SUCCESS)
                            setTimeout(function () {
                                parent.Token.remove();
                                parent.Menu.remove()
                                parent.Menu.removePermission();
                                parent.User.remove()
                                layer.close(changePasswordLayer)
                                parent.window.location.href = LOGIN_VIEW;
                                Store.remove(COMPEL_CHANGE_KEY);
                            }, 1000)
                        } else {
                            $(".mx_validator_button").attr("disabled", false)
                            LayerUtil.failMsg(e.msg != null ? e.msg : ERROR_MSG.FAIL)
                        }
                    }).post();
            }, null).do();
    });

});

function customValidate(validatorDom) {
    var data = Form.getValues($("#compelChangePasswordForm"));
    if (data.newPassword !== data.rePassword) {
        if (validatorDom.attr("name") === "newPassword" || validatorDom.attr("name") === "rePassword") {
            return {
                "retBool": true,
                "msg": "两次密码输入不一致"/*i18n-key=security_password_not_same_password*/
            };
        }
    }
}
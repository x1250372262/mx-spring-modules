export const SecurityApi = {
    //管理员登录
    LOGIN: "/mx/security/login/login",
    //修改管理员密码
    UPDATE_PASSWORD: "/mx/security/login/password",
    //修改管理员信息
    INFO_UPDATE: "/mx/security/login/update",
    //扫码登录获取二维码
    SCAN_LOGIN_GENERATE_QRCODE: "/mx/security/scan/login/generate/qrcode",
    //轮询检查二维码
    SCAN_LOGIN_CHECK_QRCODE: "/mx/security/scan/login/check/qrcode",
    //管理员退出
    LOGOUT: "/mx/security/login/logout",
    //检查是否加锁
    CHECK_LOCK: "/mx/security/login/check/lock",
    //加锁
    LOCK: "/mx/security/login/lock",
    //解锁
    UNLOCK: "/mx/security/login/unlock",
    //管理员信息
    INFO: "/mx/security/login/info",
    //左侧菜单
    MENU_NAV: "/mx/security/menu/nav"
}

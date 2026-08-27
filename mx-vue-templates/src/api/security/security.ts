export const SecurityApi = {
    //管理员登录
    ADMIN_LOGIN: "/mx/security/login/login",
    //修改管理员密码
    ADMIN_UPDATE_PASSWORD: "/mx/security/login/password",
    //修改管理员信息
    ADMIN_INFO_UPDATE: "/mx/security/login/update",
    //扫码登录获取二维码
    ADMIN_SCAN_LOGIN_GENERATE_QRCODE: "/mx/security/scan/login/generate/qrcode",
    //轮询检查二维码
    ADMIN_SCAN_LOGIN_CHECK_QRCODE: "/mx/security/scan/login/check/qrcode",
    //管理员退出
    ADMIN_LOGOUT: "/mx/security/login/logout",
    //检查是否加锁
    ADMIN_CHECK_LOCK: "/mx/security/login/check/lock",
    //加锁
    ADMIN_LOCK: "/mx/security/login/lock",
    //解锁
    ADMIN_UNLOCK: "/mx/security/login/unlock",
    //管理员信息
    ADMIN_INFO: "/mx/security/login/info",
    //左侧菜单
    MENU_NAV: "/mx/security/menu/nav"
}

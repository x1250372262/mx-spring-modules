import {User} from "@/model/security/User";
import {Menu} from "@/model/security/Menu";

export interface LoginResult {
    tokenName: string
    tokenValue: string
    isLogin: boolean
    loginId: any
    loginType: string
    tokenTimeout: number
    sessionTimeout: number
    tokenSessionTimeout: number
    tokenActivityTimeout: number
    loginDevice: string
    tag: string
    attrs: Record<string, any>
    navList: Menu[]
    userInfo: User
    permissionList: string[]
}

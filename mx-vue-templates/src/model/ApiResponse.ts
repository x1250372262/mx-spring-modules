import { ErrorCode, ErrorMsg } from "@/model/Error"

export class ApiResponse {
    private _code: string
    private _msg: string
    private _data: any
    private _attr: Record<string, any>
    [key: string]: any  // <- 允许访问平级字段

    // ========= 静态工厂方法 =========

    /** 未登录 */
    static noLogin(): ApiResponse {
        return new ApiResponse(ErrorCode.NO_LOGIN, ErrorMsg.NO_LOGIN, null, null)
    }

    /** 请求失败 */
    static requestFail(code: string, msg?: string): ApiResponse {
        return new ApiResponse(code, msg ?? "请求失败")
    }

    // ========= 构造函数 =========
    constructor(code: string, msg: string, data: any = null, attr: Record<string, any> | null = null) {
        this._code = code
        this._msg = msg
        this._data = data ?? {}
        this._attr = attr ?? {}
    }

    // ========= getter & setter =========
    get code(): string {
        return this._code
    }
    set code(value: string) {
        this._code = value
    }

    get msg(): string {
        return this._msg
    }
    set msg(value: string) {
        this._msg = value
    }

    get data(): any {
        return this._data
    }
    set data(value: any) {
        this._data = value
    }

    get attr(): Record<string, any> {
        return this._attr
    }
    set attr(value: Record<string, any>) {
        this._attr = value
    }

    // ========= 工具方法 =========
    isSuccess(): boolean {
        return this._code === "00000"
    }
}

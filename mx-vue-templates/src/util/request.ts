// src/utils/request.ts
import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse, AxiosError } from 'axios'
import { ElLoading, ElMessage } from 'element-plus'
import config from '@/config'
import { useTokenStore, HEADER_PARAM_NAME } from '@/stores/token'
import router from '@/router'
import { ApiResponse } from '@/model/ApiResponse'
import { ErrorCode, ErrorMsg } from "@/model/Error"
import { useAuthStore } from '@/stores/auth'

/**
 * 请求配置项
 */
export interface RequestOptions {
    /** 是否携带 token，默认 true（登录接口传 false） */
    isToken?: boolean
    /** 全屏 loading 文案；null 不显示，默认 null（登录可传 '登录中...'） */
    loadingText?: string | null
    /** 业务失败（非 00000）时的兜底提示文案，默认 '操作失败' */
    failMsg?: string
    /** M0007 字段校验错误交给调用方（不弹全局 toast）；仅 useMxCrud 映射表单字段时用 */
    fieldError?: boolean
}

const defaultRequestOptions: RequestOptions = {
    isToken: true,
    loadingText: null,
    failMsg: ErrorMsg.FAIL,
    fieldError: false,
}

// 获取 token store 实例（在函数内部调用，避免循环依赖）
const getTokenStore = () => useTokenStore()
const getAuthStore = () => useAuthStore()

const service: AxiosInstance = axios.create({
    baseURL: config.baseURL,
    timeout: config.timeout,
    headers: {
        'X-Requested-With': 'XMLHttpRequest',
        'Content-Type': 'application/x-www-form-urlencoded'
    }
})

/**
 * 处理 Token 过期的情况
 * @param redirect 是否跳转到登录页
 */
function handleTokenExpired(redirect: boolean = true) {
    const tokenStore = getTokenStore()
    const authStore = getAuthStore()

    tokenStore.clearToken()
    authStore.logout()

    if (redirect) {
        setTimeout(() => {
            router.push("/security/login_view")
        }, 1000)
    }
}

/**
 * 逐条 toast M0007 的字段错误信息
 * @param data M0007 的 data，可能是 [{ msg, field }] 数组，也可能是 { field: msg } 对象
 */
function toastFieldErrors(data: any) {
    if (!data) {
        return
    }
    const msgs: string[] = []
    if (Array.isArray(data)) {
        data.forEach((item: any) => {
            msgs.push(item?.msg ?? ErrorMsg.INVALID_PARAMETERS)
        })
    } else {
        // 兼容旧结构 { field: msg }
        Object.values(data as Record<string, any>).forEach((msg) => {
            msgs.push((msg as string) ?? ErrorMsg.INVALID_PARAMETERS)
        })
    }
    msgs.forEach((msg) => ElMessage.error(msg))
}

/**
 * 核心请求函数（纯 Promise，业务错误统一在层内处理）
 *
 * 约定：
 * - 成功(00000)：不 toast，返回 res，调用方 if (res.isSuccess()) 写成功逻辑
 * - 业务错误(M0007/M0012/其它)：层内统一 toast，返回 res
 * - M0007 且 fieldError=true：不 toast，调用方自行映射字段错误
 * - M0004：层内清 token 跳登录，返回 res
 * - HTTP/网络错误：层内 toast，resolve 成 code=REQUEST_FAIL 的对象（不 reject，调用方无需 try/catch）
 */
export async function request(
    url: string,
    axiosConfig: AxiosRequestConfig = {},
    options: RequestOptions = {},
): Promise<ApiResponse> {
    const finalOptions = { ...defaultRequestOptions, ...options }
    const tokenStore = getTokenStore()

    // 添加 token 到请求头
    if (finalOptions.isToken) {
        const token = tokenStore.getAccessToken()

        if (!token) {
            // token 不存在，提示并跳转登录
            ElMessage.error(ErrorMsg.NO_LOGIN)
            setTimeout(() => router.push("/security/login_view"), 1000)
            return ApiResponse.noLogin()
        }

        axiosConfig.headers = { ...(axiosConfig.headers || {}), [HEADER_PARAM_NAME]: token }
    }

    let loading: any = null
    if (finalOptions.loadingText !== null) {
        loading = ElLoading.service({
            lock: true,
            text: finalOptions.loadingText,
            background: 'rgba(0,0,0,0.3)'
        })
    }

    try {
        const axiosResponse: AxiosResponse = await service({ url, ...axiosConfig })
        const resData: ApiResponse = new ApiResponse(axiosResponse.data.code, axiosResponse.data.msg, axiosResponse.data.data ?? null)
        Object.assign(resData, axiosResponse.data)

        // 全局错误处理 - 以后端响应为准
        switch (resData.code) {
            case 'M0007':
                // 后端参数校验错误：fieldError=true 交给调用方（useMxCrud 映射到表单字段），否则全局逐条 toast
                if (!finalOptions.fieldError) {
                    toastFieldErrors(resData.data)
                }
                break
            case 'M0004':
                // Token 过期或未登录 - 以后端响应为准
                handleTokenExpired()
                break
            case 'M0012':
                ElMessage.error(resData.msg)
                break
            default:
                // 成功(00000)不 toast；其它业务错误统一 toast 兜底
                if (resData.code !== ErrorCode.SUCCESS) {
                    ElMessage.error(resData.msg ?? finalOptions.failMsg)
                }
                break
        }

        return resData
    } catch (error: any) {
        // HTTP/网络错误：全局提示，并 resolve 成 REQUEST_FAIL 对象，调用方无需 try/catch
        let msg: string
        if (error.response) {
            msg = ErrorMsg.REQUEST_FAIL + ": " + (error.response.data?.msg || error.message)
        } else {
            // 网络错误等
            msg = ErrorMsg.REQUEST_FAIL + ": " + error.message
        }
        console.error(error)
        ElMessage.error(msg)
        return ApiResponse.requestFail(ErrorCode.REQUEST_FAIL, msg)
    } finally {
        loading?.close()
    }
}

// 封装 get/post/put/delete
export function get(url: string, params?: any, options?: RequestOptions): Promise<ApiResponse> {
    return request(url, { method: 'GET', params }, options)
}

export function post(url: string, data?: any, options?: RequestOptions): Promise<ApiResponse> {
    return request(url, { method: 'POST', data }, options)
}

export function put(url: string, data?: any, options?: RequestOptions): Promise<ApiResponse> {
    return request(url, { method: 'PUT', data }, options)
}

export function del(url: string, data?: any, options?: RequestOptions): Promise<ApiResponse> {
    return request(url, { method: 'DELETE', data }, options)
}

export default service

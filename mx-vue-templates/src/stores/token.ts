import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

// 从配置文件读取，支持不同环境使用不同的 Key
export const HEADER_PARAM_NAME = import.meta.env.VITE_TOKEN_HEADER_NAME || "MxDemoToken"
export const TOKEN_STORE_KEY = import.meta.env.VITE_TOKEN_KEY || "mx_token_store"

export interface TokenInfo {
    accessToken: string | null
    expiresIn?: number | null     // 过期时间（秒）
}

// @ts-ignore
/**
 * Token 管理 Store
 *
 * 设计说明：
 * 1. Access Token: 用于所有 API 请求，有效期 7 天
 * 2. 后端会自动续期：剩余时间 < 3 天时续期为 7 天
 * 3. 前端只需要存储和传递 token，无需复杂刷新逻辑
 */
// @ts-ignore - pinia-plugin-persistedstate 插件类型定义问题
export const useTokenStore = defineStore('token', () => {
    // ========== State ==========
    const accessToken = ref<string | null>(null)
    const expiresIn = ref<number | null>(null)
    const expiresAt = ref<number | null>(null) // 过期时间戳

    // ========== Getters ==========
    /** 是否有有效的 token */
    const isLoggedIn = computed(() => !!accessToken.value)

    /** token 是否已过期 */
    const isExpired = computed(() => {
        if (!expiresAt.value) return false
        return Date.now() > expiresAt.value
    })

    // ========== Actions ==========
    /**
     * 设置 token
     * @param info token 信息
     */
    function setToken(info: TokenInfo) {
        accessToken.value = info.accessToken
        expiresIn.value = info.expiresIn || null

        if (info.expiresIn) {
            expiresAt.value = Date.now() + info.expiresIn * 1000
        } else {
            expiresAt.value = null
        }
    }

    /**
     * 获取 access token
     */
    function getAccessToken(): string | null {
        if (!accessToken.value) return null

        // 前端检查（仅优化，真实判断由后端决定）
        if (isExpired.value) {
            console.warn('Access Token 已过期')
            clearToken()
            return null
        }

        return accessToken.value
    }

    /**
     * 清除 token
     */
    function clearToken() {
        accessToken.value = null
        expiresIn.value = null
        expiresAt.value = null
    }

    return {
        // State
        accessToken,
        expiresIn,
        expiresAt,

        // Getters
        isLoggedIn,
        isExpired,

        // Actions
        setToken,
        getAccessToken,
        clearToken
    }
}, {
    persist: {
        key: TOKEN_STORE_KEY,
        storage: localStorage,
        // @ts-ignore
        paths: ['accessToken', 'expiresIn', 'expiresAt']
    }
})

// 记住密码存储管理
const REMEMBER_KEY = 'mx_remember_me'

export interface RememberData {
    userName: string
    password: string
}

export const RememberManager = {
    /**
     * 保存记住的密码
     */
    set(data: RememberData): void {
        try {
            localStorage.setItem(REMEMBER_KEY, JSON.stringify(data))
        } catch (error) {
            console.error('保存记住密码失败', error)
        }
    },

    /**
     * 获取记住的密码
     */
    get(): RememberData | null {
        try {
            const raw = localStorage.getItem(REMEMBER_KEY)
            if (!raw) return null
            return JSON.parse(raw)
        } catch (error) {
            console.error('读取记住密码失败', error)
            return null
        }
    },

    /**
     * 移除记住的密码
     */
    remove(): void {
        try {
            localStorage.removeItem(REMEMBER_KEY)
        } catch (error) {
            console.error('删除记住密码失败', error)
        }
    }
}

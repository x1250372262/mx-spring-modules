import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User } from '@/model/security/User'
import type { Menu } from '@/model/security/Menu'

/**
 * 认证管理 Store
 *
 * 统一管理用户信息、菜单、权限
 */
export const useAuthStore = defineStore('auth', () => {
    // ========== State ==========
    const user = ref<User | null>(null)
    const menuList = ref<Menu[]>([])
    const permissions = ref<string[]>([])
    const isLoggedIn = ref(false)

    // ========== Getters ==========
    /** 是否有某个权限 */
    const hasPermission = (permission: string): boolean => {
        return permissions.value.includes(permission)
    }

    /** 是否有某些权限（任意一个） */
    const hasAnyPermission = (permissionsList: string[]): boolean => {
        return permissionsList.some(p => permissions.value.includes(p))
    }

    /** 是否有所有权限 */
    const hasAllPermissions = (permissionsList: string[]): boolean => {
        return permissionsList.every(p => permissions.value.includes(p))
    }

    /** 获取用户昵称 */
    const userName = computed(() => user.value?.realName || user.value?.userName || '未登录')

    /** 获取用户头像 */
    const userAvatar = computed(() => user.value?.photoUri || '')

    // ========== Actions ==========
    /**
     * 登录成功后的初始化
     */
    function login(loginData: {
        userInfo: User
        navList: Menu[]
        permissionList: string[]
    }) {
        user.value = loginData.userInfo
        menuList.value = loginData.navList || []
        permissions.value = loginData.permissionList || []
        isLoggedIn.value = true
    }

    /**
     * 登出
     */
    function logout() {
        user.value = null
        menuList.value = []
        permissions.value = []
        isLoggedIn.value = false
    }

    /**
     * 更新用户信息
     */
    function updateUser(info: Partial<User>) {
        if (user.value) {
            user.value = { ...user.value, ...info }
        }
    }

    /**
     * 刷新菜单
     */
    function refreshMenus(menus: Menu[]) {
        menuList.value = menus
    }

    /**
     * 刷新权限
     */
    function refreshPermissions(newPermissions: string[]) {
        permissions.value = newPermissions
    }

    return {
        // State
        user,
        menuList,
        permissions,
        isLoggedIn,

        // Getters
        hasPermission,
        hasAnyPermission,
        hasAllPermissions,
        userName,
        userAvatar,

        // Actions
        login,
        logout,
        updateUser,
        refreshMenus,
        refreshPermissions
    }
}, {
    persist: {
        key: 'mx_auth_store',
        storage: localStorage,
        // @ts-ignore
        paths: ['user', 'menuList', 'permissions', 'isLoggedIn']
    }
})

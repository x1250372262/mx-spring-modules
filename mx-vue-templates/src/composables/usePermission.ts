import { useAuthStore } from '@/stores/auth'

/**
 * 权限检查工具函数
 */

/**
 * 检查是否有某个权限
 * @param permission 权限标识
 */
export function hasPermission(permission: string): boolean {
    const authStore = useAuthStore()
    return authStore.hasPermission(permission)
}

/**
 * 检查是否有某些权限（任意一个）
 * @param permissions 权限列表
 */
export function hasAnyPermission(permissions: string[]): boolean {
    const authStore = useAuthStore()
    return authStore.hasAnyPermission(permissions)
}

/**
 * 检查是否有所有权限
 * @param permissions 权限列表
 */
export function hasAllPermissions(permissions: string[]): boolean {
    const authStore = useAuthStore()
    return authStore.hasAllPermissions(permissions)
}

import { createRouter, createWebHistory } from 'vue-router'
import routes from './router'
import { useTokenStore } from '@/stores/token'

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 全局路由守卫
router.beforeEach((to, from, next) => {
    const tokenStore = useTokenStore()
    
    if (to.path.startsWith('/admin') || (to.path.startsWith('/security') && to.path != "/security/login_view")) {
        if (!tokenStore.isLoggedIn) {
            next('/security/login_view')
        } else {
            next()
        }
    } else {
        next()
    }
})

export default router

import type {RouteRecordRaw} from 'vue-router'

const routes: RouteRecordRaw[] = [
    {path: '/', redirect: '/admin/home'},
    {
        path: '/security/login_view',
        name: 'Login',
        component: () => import('@/views/security/LoginView.vue')
    },
    {
        path: '/admin',
        name: 'Admin',
        component: () => import('@/layouts/AdminLayout.vue'),
        children: [
            {
                path: 'home',
                name: 'Home',
                component: () => import('@/views/admin/Home.vue'),
                meta: {title: '首页'}
            },
            {
                path: 'system/banner',
                name: 'SystemBanner',
                component: () => import('@/views/admin/system/Banner.vue'),
                meta: {title: '轮播图管理'}
            },
            {
                path: 'system/return/reason',
                name: 'SystemReturnReason',
                component: () => import('@/views/admin/system/ReturnReason.vue'),
                meta: {title: '退款原因'}
            }
        ]
    },
    {
        path: '/security',
        component: () => import('@/layouts/AdminLayout.vue'),
        children: [
            {
                path: 'admin/info',
                name: 'Info',
                component: () => import('@/views/security/admin/Info.vue'),
                meta: {title: '个人信息'}
            },
            {
                path: 'admin/update_password',
                name: 'UpdatePassword',
                component: () => import('@/views/security/admin/UpdatePassword.vue'),
                meta: {title: '修改密码'}
            },
            {
                path: 'role/list',
                name: 'RoleList',
                component: () => import('@/views/security/role/RoleList.vue'),
                meta: {title: '角色管理'}
            },
            {
                path: 'log/list',
                name: 'LogList',
                component: () => import('@/views/security/log/LogList.vue'),
                meta: {title: '操作日志'}
            },
            {
                path: 'user/list',
                name: 'UserList',
                component: () => import('@/views/security/user/UserList.vue'),
                meta: {title: '人员管理'}
            },
            {
                path: 'user/role/list',
                name: 'UserRoleList',
                component: () => import('@/views/security/user/role/UserRoleList.vue'),
                // activeMenu：左侧菜单保持高亮「人员管理」
                meta: {title: '人员角色列表', activeMenu: '/security/user/list'}
            },
            {
                path: 'menu/list',
                name: 'MenuList',
                component: () => import('@/views/security/menu/MenuList.vue'),
                meta: {title: '菜单管理'}
            }
        ]
    }
]

export default routes

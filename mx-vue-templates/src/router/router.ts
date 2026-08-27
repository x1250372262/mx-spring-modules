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
                path: 'user',
                name: 'User',
                component: () => import('@/views/admin/User.vue'),
                meta: {title: '用户管理'}
            },
            {
                path: 'settings',
                name: 'Settings',
                component: () => import('@/views/admin/Settings.vue'),
                meta: {title: '系统设置'}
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
                component: () => import('@/views/security/role/list.vue'),
                meta: {title: '角色管理'}
            },
            {
                path: 'log/list',
                name: 'LogList',
                component: () => import('@/views/security/log/list.vue'),
                meta: {title: '操作日志'}
            },
            {
                path: 'user/list',
                name: 'UserList',
                component: () => import('@/views/security/user/list.vue'),
                meta: {title: '人员管理'}
            },
            {
                path: 'user/role/list',
                name: 'UserRoleList',
                component: () => import('@/views/security/user/role/list.vue'),
                // activeMenu：左侧菜单保持高亮「人员管理」
                meta: {title: '人员角色列表', activeMenu: '/security/user/list'}
            },
            {
                path: 'menu/list',
                name: 'MenuList',
                component: () => import('@/views/security/menu/list.vue'),
                meta: {title: '菜单管理'}
            }
        ]
    }
]

export default routes

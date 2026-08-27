import type { Menu } from '@/model/security/Menu'

/**
 * 把后端返回的扁平菜单列表（pid 关联）组装成树形结构
 * 已经是树形（带非空 children）的列表会原样返回
 */
export function buildMenuTree(list: Menu[]): Menu[] {
    if (!list || list.length === 0) return []
    if (list.some(item => item.children && item.children.length > 0)) {
        return list
    }

    const map = new Map<string, Menu>()
    list.forEach(item => {
        if (item.id) map.set(item.id, { ...item, children: [] })
    })

    const roots: Menu[] = []
    list.forEach(item => {
        const node = map.get(item.id!)
        if (!node) return
        const pid = item.pid
        if (pid && pid !== '0' && map.has(pid)) {
            map.get(pid)!.children!.push(node)
        } else {
            roots.push(node)
        }
    })

    const sortFn = (a: Menu, b: Menu) => (a.sort || 0) - (b.sort || 0)
    const sortTree = (nodes: Menu[]) => {
        nodes.sort(sortFn)
        nodes.forEach(n => n.children && sortTree(n.children))
    }
    sortTree(roots)

    return roots
}

/**
 * 菜单项的导航 index（el-menu 的 index，router 模式下即点击跳转的路由）
 *
 * 老数据兼容：菜单数据里有 path 和 url 两个字段
 * - path：老方案用来做侧边栏定位（子页面高亮），已废弃，不再参与导航
 * - url ：真实跳转路径，但老数据带 .html 后缀（如 /security/user/list.html），这里去掉转成 Vue 路由
 * 后续后端返回不带 .html 的 url、且不再需要 path 后，这里直接 return menu.url 或 menu.id 即可。
 */
export function getMenuIndex(menu: Menu): string {
    if (menu.url) return menu.url.replace(/\.html$/, '')
    return menu.id || ''
}

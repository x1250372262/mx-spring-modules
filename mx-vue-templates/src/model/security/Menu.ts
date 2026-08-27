export interface Menu {
    id?: string
    pid?: string
    name?: string
    i18nKey?: string
    value?: string
    icon?: string
    // path 已废弃（老方案用它做侧边栏定位），不再使用
    url?: string
    sort?: number
    type?: number
    permission?: string
    children?: Menu[]
}

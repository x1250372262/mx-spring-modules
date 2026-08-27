import { defineStore } from 'pinia'
import { ref } from 'vue'

/** 单个标签页 */
export interface TagView {
    /** 路由路径 */
    path: string
    /** 标签标题 */
    title: string
}

/** 固定在标签栏、不可关闭的页面（首页） */
export const affixPaths = ['/admin/home']

/** 标签最大数量：超出后自动移除最早的非固定标签 */
export const MAX_TAGS = 20

/**
 * 顶部多标签页 Store
 * 已打开的标签持久化到 localStorage，刷新/关浏览器后保留
 */
export const useTagsStore = defineStore('tags', () => {
    /** 已打开的标签列表 */
    const visitedViews = ref<TagView[]>([])

    /** 添加标签（已存在则忽略；超过最大数量移除最早的非固定标签） */
    const addView = (view: TagView) => {
        if (!view.path) return
        if (visitedViews.value.some((v) => v.path === view.path)) return
        visitedViews.value.push(view)

        if (visitedViews.value.length > MAX_TAGS) {
            const idx = visitedViews.value.findIndex((v) => !affixPaths.includes(v.path))
            if (idx > -1) visitedViews.value.splice(idx, 1)
        }
    }

    /** 删除标签（固定标签不可删） */
    const delView = (path: string) => {
        visitedViews.value = visitedViews.value.filter(
            (v) => v.path !== path || affixPaths.includes(v.path)
        )
    }

    /** 关闭其他标签（保留当前 + 固定标签） */
    const delOthersViews = (path: string) => {
        visitedViews.value = visitedViews.value.filter(
            (v) => v.path === path || affixPaths.includes(v.path)
        )
    }

    /** 关闭所有标签（保留固定标签） */
    const delAllViews = () => {
        visitedViews.value = visitedViews.value.filter((v) => affixPaths.includes(v.path))
    }

    /** 初始化固定标签（把固定路径的标签加进来，首页默认第一个） */
    const initAffixViews = (views: TagView[]) => {
        affixPaths.forEach((p) => {
            const view = views.find((v) => v.path === p)
            if (view) addView(view)
        })
    }

    return {
        visitedViews,
        addView,
        delView,
        delOthersViews,
        delAllViews,
        initAffixViews
    }
}, {
    persist: {
        key: 'mx_tags_views',
        storage: localStorage,
        // @ts-ignore - pinia-plugin-persistedstate 类型定义问题
        paths: ['visitedViews']
    }
})

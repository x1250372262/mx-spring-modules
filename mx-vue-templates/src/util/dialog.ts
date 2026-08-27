import { ref, computed } from 'vue'

/**
 * 弹窗尺寸配置（类似 Bootstrap）
 */
export const DIALOG_SIZES = {
  sm: '400px',
  md: '500px',
  lg: '700px',
  xl: '900px',
  full: '95%',
} as const

export type DialogSize = keyof typeof DIALOG_SIZES

/**
 * 弹窗状态管理 composable
 * 
 * @param options
 * @param options.size 弹窗尺寸，默认 'lg'
 * @param options.titleMap 标题映射 { detail: '详情', edit: '编辑', create: '新增' }
 * @param options.defaultTitle 默认标题前缀
 * 
 * @example
 * const dialog = useDialog({ size: 'lg', defaultTitle: '日志' })
 * // dialog.visible, dialog.width, dialog.title(readonly/isEdit)
 */
export function useDialog(options?: {
  size?: DialogSize
  defaultTitle?: string
  titleMap?: { detail?: string; edit?: string; create?: string }
}) {
  const size = ref<DialogSize>(options?.size || 'lg')
  const defaultTitle = options?.defaultTitle || ''
  const titleMap = options?.titleMap || {}

  const width = computed(() => DIALOG_SIZES[size.value])

  /**
   * 根据模式生成标题
   * @param readonly 是否只读（详情）
   * @param isEditMode 是否编辑模式
   */
  const getTitle = (readonly: boolean, isEditMode: boolean) => {
    if (readonly) return titleMap.detail || `${defaultTitle}详情`
    if (isEditMode) return titleMap.edit || `编辑${defaultTitle}`
    return titleMap.create || `新增${defaultTitle}`
  }

  return {
    size,
    width,
    getTitle,
  }
}

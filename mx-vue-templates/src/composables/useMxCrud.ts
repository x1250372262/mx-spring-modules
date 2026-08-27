import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { get, post } from '@/util/request'
import { useDialog } from '@/util/dialog'
import { useMxForm, type MxFieldType } from './useMxForm'

/**
 * useMxCrud 的配置项
 */
export interface MxCrudOptions {
  /** 弹窗标题前缀，如 '用户' → 新增用户/编辑用户/用户详情 */
  title?: string
  /** 弹窗尺寸：sm=400 / md=500 / lg=700 / xl=900 / full=95% */
  size?: 'sm' | 'md' | 'lg' | 'xl' | 'full'
  /** 详情接口地址 */
  detailUrl?: string
  /** 新增接口地址 */
  createUrl?: string
  /** 修改接口地址，编辑提交时会自动拼接 id：updateUrl/{id} */
  updateUrl?: string
  /** 字段类型转换表，透传给 useMxForm */
  types?: Record<string, MxFieldType>
  /** 字段过滤标记，透传给 useMxForm（Filter.NO_GET / NO_SET / NO_CLEAR） */
  filters?: Record<string, string | string[]>
  /** 表单校验规则，页面把返回的 rules 绑到 el-form 的 :rules 上，submit 时自动校验 */
  rules?: Record<string, any>
  /** 行主键字段，默认 'id' */
  rowKey?: string
}

/**
 * 标准「列表 + 弹窗 CRUD」组合式函数
 *
 * 内部组合了 useMxForm（data/getValue/setValue/reset），并在此之上管理
 * 弹窗开关和新增/编辑/详情/保存动作。页面只需要：
 * 1. 写弹窗 HTML，v-model 绑到返回的 data
 * 2. 把 openCreate/openEdit/openDetail 绑到 MxTable 的 @create/@update/@detail 事件
 * 3. 保存按钮调 submit(() => tableRef?.refresh())
 */
export function useMxCrud(options: MxCrudOptions = {}) {
  // useMxForm：负责表单数据的取值/赋值/类型转换/重置
  const { data, getValue, setValue, reset } = useMxForm({
    types: options.types,
    filters: options.filters,
  })

  /** 弹窗是否可见，页面 el-dialog 的 v-model 绑定它 */
  const dialogVisible = ref(false)

  /** 是否详情模式（true = 只读展示） */
  const readonly = ref(false)

  /** 是否编辑模式（true = 保存走修改接口） */
  const isEdit = ref(false)

  /** 提交中状态，控制保存按钮的 loading */
  const submitting = ref(false)

  /** 表单校验规则，页面绑到 el-form 的 :rules 上 */
  const rules = options.rules || {}

  /** el-form 实例，页面在 el-form 上写 ref="formRef" 绑定，submit 里用它做校验 */
  const formRef = ref()

  /** 后端 M0007 返回的字段错误：{ field: msg }，页面绑到 el-form-item 的 :error 上 */
  const errors = reactive<Record<string, string>>({})

  /** 当前操作行的主键值，编辑提交时拼到 updateUrl 后面 */
  const currentId = ref('')

  /** 行主键字段名，默认 'id' */
  const rowKey = options.rowKey || 'id'

  /** 清空所有字段错误 */
  const clearErrors = () => {
    Object.keys(errors).forEach((k) => delete errors[k])
  }

  /**
   * 后端错误映射
   * 有 field 的一律写到对应字段（页面绑 :error 即显示）；
   * 没 field 的通用错误用 toast 兜底
   */
  const setBackendErrors = (list: any[]) => {
    const toasts: string[] = []
    ;(list || []).forEach((item: any) => {
      const msg = item?.msg
      if (item?.field) {
        // 同一字段多条错误拼接显示
        errors[item.field] = errors[item.field] ? `${errors[item.field]}；${msg}` : msg
      } else if (msg) {
        toasts.push(msg)
      }
    })
    toasts.forEach((m) => ElMessage.error(m))
  }

  // 表单数据一变化（用户修改），清掉后端错误，避免残留
  watch(data, () => clearErrors(), { deep: true })

  // 弹窗标题与宽度（沿用已有的 useDialog）
  const dialog = useDialog({ size: options.size || 'lg', defaultTitle: options.title || '' })
  /** 弹窗宽度（px） */
  const width = dialog.width
  /** 弹窗标题（根据 新增/编辑/详情 自动变化） */
  const title = computed(() => dialog.getTitle(readonly.value, isEdit.value))

  /** 新增：清空表单和错误，打开弹窗 */
  const openCreate = () => {
    reset()
    clearErrors()
    currentId.value = ''
    readonly.value = false
    isEdit.value = false
    dialogVisible.value = true
  }

  /** 拉取详情并回填表单（编辑/详情共用） */
  const fetchDetail = async (row: any, ro: boolean) => {
    clearErrors()
    currentId.value = row[rowKey]
    readonly.value = ro
    isEdit.value = !ro
    if (!options.detailUrl) {
      ElMessage.warning('未配置详情接口')
      return
    }
    const res = await get(`${options.detailUrl}/${row[rowKey]}`, {}, { failMsg: '加载详情失败' })
    if (res.isSuccess()) {
      setValue(res.data)
      dialogVisible.value = true
    }
  }

  /** 编辑：拉取详情回填后打开弹窗 */
  const openEdit = (row: any) => fetchDetail(row, false)

  /** 详情：只读打开弹窗 */
  const openDetail = (row: any) => fetchDetail(row, true)

  /**
   * 保存
   * 先做前端校验（配置了 rules 时），再按 新增/编辑 走对应接口，成功回调刷新表格
   */
  const submit = async (onSuccess?: () => void) => {
    if (readonly.value) {
      return
    }

    // 配置了 rules 且有表单实例时，先校验再提交；不通过直接返回
    if (formRef.value && Object.keys(rules).length > 0) {
      const valid = await formRef.value.validate().then(() => true).catch(() => false)
      if (!valid) {
        return
      }
    }

    clearErrors()
    submitting.value = true

    // 校验接口配置：编辑必须配 updateUrl（并拼接 id），新增必须配 createUrl
    let url = ''
    if (isEdit.value) {
      if (!options.updateUrl) {
        ElMessage.warning('未配置修改接口')
        submitting.value = false
        return
      }
      // 编辑时拼接 id：updateUrl/{id}，和详情接口一致
      url = `${options.updateUrl}/${currentId.value}`
    } else {
      if (!options.createUrl) {
        ElMessage.warning('未配置新增接口')
        submitting.value = false
        return
      }
      url = options.createUrl
    }

    try {
      const res = await post(url, getValue(), { fieldError: true, failMsg: '操作失败' })
      if (res.isSuccess()) {
        ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
        dialogVisible.value = false
        onSuccess?.()
      } else if (res.code === 'M0007') {
        // 后端字段校验错误：映射到对应表单字段，不弹 toast
        setBackendErrors(res.data)
      }
    } finally {
      submitting.value = false
    }
  }

  return {
    data, getValue, setValue, reset,
    dialogVisible, readonly, isEdit, submitting, title, width,
    formRef, rules, errors,
    openCreate, openEdit, openDetail, submit,
  }
}

<template>
  <div class="mx-table-container">
    <!-- 搜索表单区域：字段由页面 #search 插槽写死，搜索/重置按钮内置 -->
    <div v-if="hasSearchSlot" class="search-area">
      <el-form :model="searchForm" inline label-width="80px">
        <slot name="search" :form="searchForm" />
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><RefreshLeft /></el-icon> 重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格上方操作按钮 -->
    <div class="toolbar-area">
      <div class="toolbar-content">
        <div class="toolbar-left">
          <el-button v-if="showCreate" type="primary" @click="emit('create')">
            <el-icon><Plus /></el-icon> 新增
          </el-button>
          <el-button v-if="showBatchDelete" type="danger" @click="handleBatchDelete">
            <el-icon><Delete /></el-icon> 批量删除
          </el-button>
          <slot name="toolbar-left" />
        </div>
        <div class="toolbar-right">
          <el-button v-if="showExport" @click="handleExport">
            <el-icon><Download /></el-icon> 导出
          </el-button>
          <el-dropdown trigger="click">
            <el-button plain>
              <el-icon><Tools /></el-icon> 列显示
            </el-button>
            <template #dropdown>
              <el-dropdown-menu style="max-height: 300px; overflow-y: auto;">
                <el-dropdown-item
                    v-for="col in props.columns"
                    :key="col.field"
                    style="display: flex; align-items: center; padding: 8px 12px;"
                >
                  <el-checkbox v-model="visibleColumnsMap[col.field]">{{ col.title }}</el-checkbox>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </div>

    <!-- 主表格 -->
    <el-table
        ref="tableRef"
        :data="tableData"
        border
        style="width: 100%"
        :row-key="rowKeyField"
        :tree-props="treeProps"
        :default-expand-all="defaultExpandAll"
        :header-cell-style="{ background: '#f5f7fa', color: '#303133' }"
        v-loading="loading"
        v-bind="tableProps"
        v-on="tableEvents"
        @selection-change="handleSelectionChange"
        @sort-change="handleSortChange"
    >
      <!-- 选择列 -->
      <el-table-column
          v-if="showCheckbox"
          type="selection"
          width="55"
          :reserve-selection="true"
          :selectable="selectableFn"
      />

      <!-- 动态列 -->
      <el-table-column
          v-for="col in visibleColumns"
          :key="col.field"
          :prop="col.field"
          :label="col.title"
          :align="col.align || 'center'"
          :width="col.width"
          :sortable="col.sortable"
      >
          <template #default="scope">
            <!-- 自定义列插槽优先 -->
            <slot v-if="$slots[col.field]" :name="col.field" v-bind="scope" />
            <!-- 状态开关列：配合 statusUrl 配置，只在用户点击时调用状态接口，成功才切换 -->
            <el-switch
                v-else-if="col.type === 'switch'"
                v-model="scope.row[col.field]"
                :active-value="statusActiveValue"
                :inactive-value="statusInactiveValue"
                :before-change="() => handleStatusChange(scope.row)"
            />
            <!-- 图片列：缩略图，点击用自定义弹窗放大（el-image 自带预览会困在表格层级里） -->
            <el-image
                v-else-if="col.type === 'image' && scope.row[col.field]"
                :src="scope.row[col.field]"
                fit="cover"
                style="width: 40px; height: 40px; border-radius: 4px; cursor: pointer;"
                @click="openImagePreview(scope.row[col.field])"
            />
            <!-- 有 formatter 用 v-html 渲染 HTML -->
            <span v-else-if="col.formatter" v-html="formatValue(scope.row, col)" />
            <!-- 默认文本 -->
            <span v-else>{{ scope.row[col.field] }}</span>
          </template>
      </el-table-column>

      <!-- 操作列：标准按钮(详情/编辑/删除)自动渲染，#operation 插槽追加额外按钮 -->
      <el-table-column
          v-if="showOperation"
          label="操作"
          :fixed="isMobile ? false : 'right'"
          :width="operationWidth"
          align="center"
      >
        <template #default="scope">
          <el-button
              v-if="showDetail"
              link
              type="info"
              @click="emit('detail', scope.row)"
          >
            详情
          </el-button>
          <el-button
              v-if="showUpdate"
              link
              type="primary"
              @click="emit('update', scope.row)"
          >
            编辑
          </el-button>
          <el-button
              v-if="showDelete"
              link
              type="danger"
              @click="handleDelete(scope.row)"
          >
            删除
          </el-button>
          <slot name="operation" v-bind="scope" />
        </template>
      </el-table-column>

      <!-- 外部自定义列插槽 -->
      <slot />
    </el-table>

    <!-- 分页 -->
    <el-pagination
        v-model:current-page="pagination.currentPage"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="pageSizes"
        :layout="paginationLayout"
        @current-change="handleCurrentChange"
        @size-change="handleSizeChange"
        style="margin-top: 16px; justify-content: flex-end;"
    />

    <!-- 图片预览弹窗：append-to-body 渲染到 body 顶层，避免被表格层级盖住；尺寸贴合图片，最大 80vw/80vh -->
    <el-dialog
        v-model="imagePreviewVisible"
        title="预览图片"
        width="fit-content"
        class="image-preview-dialog"
        append-to-body
        align-center
        :close-on-click-modal="true"
    >
      <img
          :src="imagePreviewUrl"
          style="display: block; min-width: 300px; min-height: 200px; max-width: 80vw; max-height: 80vh; object-fit: contain; border-radius: 4px;"
      />
    </el-dialog>
  </div>
</template>

<script lang="ts" setup>
import { useSlots, useAttrs, reactive, ref, computed, watch, onMounted, onBeforeUnmount } from 'vue'
import { get, post } from '@/util/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, RefreshLeft, Plus, Delete, Download, Tools } from '@element-plus/icons-vue'

/**
 * 事件定义（声明后不会再被 useAttrs 透传给 el-table）
 */
const emit = defineEmits<{
  /** 列表加载成功，参数为当前页数据 */
  (e: 'load-success', data: any[]): void
  /** 点击「新增」按钮，由页面自己打开弹窗 */
  (e: 'create'): void
  /** 点击「编辑」按钮，参数为当前行 */
  (e: 'update', row: any): void
  /** 点击「详情」按钮，参数为当前行 */
  (e: 'detail', row: any): void
}>()

/**
 * 属性与事件分离：让 el-table 支持透传 height 等额外属性
 */
const attrs = useAttrs()
/** 透传给 el-table 的非事件属性 */
const tableProps: Record<string, any> = {}
/** 透传给 el-table 的事件（onXxx 转为 xxx 事件） */
const tableEvents: Record<string, any> = {}

// 把 useAttrs 拿到的属性按「事件/普通属性」分流
Object.keys(attrs).forEach((key) => {
  if (key.startsWith('on')) {
    // onXxx → xxx（驼峰转短横线），作为 el-table 事件
    const eventName = key
        .slice(2)
        .replace(/([A-Z])/g, '-$1')
        .toLowerCase()
        .replace(/^-/, '')
    tableEvents[eventName] = attrs[key]
  } else {
    tableProps[key] = attrs[key]
  }
})

/**
 * 列配置类型
 */
interface Column {
  /** 字段名，对应行数据的 key */
  field: string
  /** 列标题 */
  title?: string
  /** 列宽 */
  width?: string | number
  /** 对齐方式，默认 center */
  align?: string
  /** 是否可排序（'custom' 为服务端排序） */
  sortable?: boolean | 'custom'
  /** 列类型：image 图片列（缩略图点击放大）/ switch 状态开关列 / text 文本列 */
  type?: 'image' | 'switch' | 'text'
  /** 是否复选框列 */
  checkbox?: boolean
  /** 自定义格式化函数，返回值支持 HTML */
  formatter?: (value: any, row: any) => any
  /** 其他扩展属性 */
  [key: string]: any
}

/**
 * 组件 Props 定义
 */
const props = withDefaults(
    defineProps<{
      /** 列配置 */
      columns?: Column[]
      /** 列表接口地址 */
      listUrl?: string
      /** 删除接口地址 */
      deleteUrl?: string
      /** 状态切换接口地址 */
      statusUrl?: string
      /** 导出接口地址 */
      exportUrl?: string
      /** 额外的固定查询参数，会和搜索条件合并 */
      searchParams?: Record<string, any>
      /** 是否挂载后自动加载列表 */
      autoFetch?: boolean
      /** 行主键字段，默认 'id' */
      rowKey?: string
      /** 每页条数选项 */
      pageSizes?: number[]
      /** 是否显示操作列 */
      showOperation?: boolean
      /** 是否显示新增按钮 */
      showCreate?: boolean
      /** 是否显示编辑按钮 */
      showUpdate?: boolean
      /** 是否显示详情按钮 */
      showDetail?: boolean
      /** 是否显示删除按钮 */
      showDelete?: boolean
      /** 是否显示批量删除按钮 */
      showBatchDelete?: boolean
      /** 是否显示状态切换 */
      showStatus?: boolean
      /** 是否显示导出按钮 */
      showExport?: boolean
      /** 是否显示选择复选框 */
      showCheckbox?: boolean
      /** 操作列宽度 */
      operationWidth?: number | string
      /** 状态字段名 */
      statusField?: string
      /** 状态启用值 */
      statusActiveValue?: any
      /** 状态禁用值 */
      statusInactiveValue?: any
      /** 树形表格子节点配置 */
      treeProps?: {
        children?: string
        hasChildren?: string
      }
      /** 树形表格默认展开全部 */
      defaultExpandAll?: boolean
      /** 列显示配置的本地存储 key，每个页面传一个唯一值，避免互相污染 */
      columnStorageKey?: string
    }>(),
    {
      columns: () => [],
      listUrl: '',
      autoFetch: true,
      rowKey: 'id',
      pageSizes: () => [10, 20, 50, 100],
      showOperation: true,
      showCreate: true,
      showUpdate: true,
      showDetail: false,
      showDelete: true,
      showBatchDelete: true,
      showStatus: false,
      showExport: false,
      showCheckbox: true,
      operationWidth: 200,
      statusField: 'status',
      statusActiveValue: 1,
      statusInactiveValue: 0,
      treeProps: () => ({ children: 'children', hasChildren: 'hasChildren' }),
      defaultExpandAll: false,
      columnStorageKey: '',
    }
)

/** 插槽对象，用于判断页面是否提供了某些插槽 */
const slots = useSlots()
/** 是否渲染搜索区（页面提供了 #search 插槽） */
const hasSearchSlot = computed(() => !!slots.search)

/** el-table 实例，供 defineExpose 里的 clearSelection 等使用 */
const tableRef = ref()
/** 表格当前页数据 */
const tableData = ref<any[]>([])
/** 表格加载中状态 */
const loading = ref(false)
/** 当前选中的行 */
const selectedRows = ref<any[]>([])
/** 当前排序字段 */
const sortField = ref('')
/** 当前排序方向：asc / desc */
const sortOrder = ref('')

/** 分页数据 */
const pagination = reactive({
  /** 当前页码 */
  currentPage: 1,
  /** 每页条数 */
  pageSize: 10,
  /** 总条数 */
  total: 0,
})

/** 搜索表单数据，由页面 #search 插槽里的 v-model 写入 */
const searchForm = reactive<Record<string, any>>({})

/** Row Key 字段（Element Plus Table 要求） */
const rowKeyField = computed(() => props.rowKey || 'id')

/** 列显示配置的本地存储大 key（所有页面共用一个） */
const STORE_KEY = 'mx-column-store'

/** 当前页面的列显示配置子 key（按页面隔离） */
const columnKey = computed(() => props.columnStorageKey || props.listUrl || 'mx_table_visible_columns')

/** 读整个 store：本地存储里所有页面的列显示配置 */
const readStore = (): Record<string, Record<string, boolean>> => {
  const saved = localStorage.getItem(STORE_KEY)
  if (saved) {
    try {
      return JSON.parse(saved) || {}
    } catch (e) {
      // 存储损坏时忽略，走默认全显示
    }
  }
  return {}
}

/** 写整个 store */
const writeStore = (store: Record<string, Record<string, boolean>>) => {
  localStorage.setItem(STORE_KEY, JSON.stringify(store))
}

/** 选中行变化处理，同步到 selectedRows */
const handleSelectionChange = (val: any[]) => {
  selectedRows.value = val
}
/** 行是否可勾选（有主键的行才可选） */
const selectableFn = (row: any) => row && row[props.rowKey || 'id'] !== undefined

/** 格式化单元格显示值，有 formatter 就调用，否则原样返回 */
const formatValue = (row: any, col: Column) => {
  const value = row[col.field]
  if (col.formatter) {
    return col.formatter(value, row)
  }
  return value ?? ''
}

/** 图片预览弹窗是否可见 */
const imagePreviewVisible = ref(false)
/** 图片预览地址 */
const imagePreviewUrl = ref('')
/** 打开图片预览 */
const openImagePreview = (url: string) => {
  imagePreviewUrl.value = url
  imagePreviewVisible.value = true
}

/** 搜索：回到第一页并重新加载 */
const handleSearch = () => {
  pagination.currentPage = 1
  fetchData()
}

/** 重置：清空搜索条件，回到第一页重新加载 */
const handleReset = () => {
  Object.keys(searchForm).forEach((key) => {
    searchForm[key] = undefined
  })
  pagination.currentPage = 1
  fetchData()
}

/** 列显示控制映射：{ 字段名: 是否显示 } */
const visibleColumnsMap = reactive<Record<string, boolean>>({})

/** 当前应显示的列（按 visibleColumnsMap 过滤） */
const visibleColumns = computed(() => props.columns?.filter((col) => visibleColumnsMap[col.field]) || [])

/** 初始化列显示状态（优先读本地存储里当前页面的配置） */
const loadVisibleColumns = () => {
  const store = readStore()
  const map = store[columnKey.value] || {}
  props.columns?.forEach((col) => {
    visibleColumnsMap[col.field] = map[col.field] ?? true
  })
}

// watch 保证异步 columns 也能初始化
watch(() => props.columns, loadVisibleColumns, { immediate: true })

// 保存列显示配置到本地存储（更新当前页面的子配置后写回整个 store）
watch(
    visibleColumnsMap,
    () => {
      const store = readStore()
      store[columnKey.value] = { ...visibleColumnsMap }
      writeStore(store)
    },
    { deep: true }
)

/** 拉取列表数据（可指定页码/每页条数，带搜索、排序参数） */
const fetchData = async (page?: number, pageSize?: number) => {
  if (!props.listUrl) {
    return
  }
  loading.value = true
  if (page) {
    pagination.currentPage = page
  }
  if (pageSize) {
    pagination.pageSize = pageSize
  }

  const params: Record<string, any> = {
    page: pagination.currentPage,
    pageSize: pagination.pageSize,
    ...searchForm,
    ...(props.searchParams || {}),
  }
  if (sortField.value && sortOrder.value) {
    params.sortField = sortField.value
    params.sortOrder = sortOrder.value
  }

  try {
    const res = await get(props.listUrl, params, { failMsg: '加载失败' })
    if (res.isSuccess()) {
      tableData.value = res.data.resultData || []
      pagination.total = res.data.recordCount || 0
      emit('load-success', tableData.value)
    }
  } finally {
    loading.value = false
  }
}

/** 页码变化：跳转并重新加载 */
const handleCurrentChange = (page: number) => fetchData(page)
/** 每页条数变化：回到第一页重新加载 */
const handleSizeChange = (size: number) => fetchData(1, size)

/** 排序变化处理：记录排序字段/方向，重新加载 */
const handleSortChange = ({ prop, order }: any) => {
  sortField.value = order ? prop : ''
  sortOrder.value = order === 'ascending' ? 'asc' : order === 'descending' ? 'desc' : ''
  fetchData(1)
}

/** 删除单行：确认后调删除接口 */
const handleDelete = (row: any) => {
  const deleteUrl = props.deleteUrl
  if (!deleteUrl) {
    ElMessage.warning('未配置删除接口')
    return
  }
  ElMessageBox.confirm('确定要删除该数据吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
    customClass: 'mx-confirm',
    closeOnClickModal: false,
  }).then(async () => {
    loading.value = true
    const ids = row[props.rowKey]
    const res = await post(`${deleteUrl}`, { 'ids[]': ids }, { failMsg: '删除失败' })
    if (res.isSuccess()) {
      ElMessage.success('删除成功')
      fetchData()
    }
    loading.value = false
  }).catch(() => {})
}

/** 批量删除：确认后按选中行的主键列表调删除接口 */
const handleBatchDelete = () => {
  const deleteUrl = props.deleteUrl
  if (!deleteUrl) {
    ElMessage.warning('未配置删除接口')
    return
  }
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要删除的数据')
    return
  }
  ElMessageBox.confirm(`确定要删除选中的 ${selectedRows.value.length} 条数据吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
    customClass: 'mx-confirm',
    closeOnClickModal: false,
  }).then(async () => {
    loading.value = true
    const ids = selectedRows.value.map((row) => row[props.rowKey])
    const res = await post(deleteUrl, { 'ids[]': ids }, { failMsg: '删除失败' })
    if (res.isSuccess()) {
      ElMessage.success('批量删除成功')
      fetchData()
    }
    loading.value = false
  }).catch(() => {})
}

/**
 * 状态切换：只在用户点击开关时触发（before-change）
 * 提交目标状态到状态接口，接口成功返回 true（开关切换），失败返回 false（开关保持原状）
 */
const handleStatusChange = async (row: any): Promise<boolean> => {
  if (!props.statusUrl) {
    ElMessage.warning('未配置状态接口')
    return false
  }
  // 点击后的目标状态（和当前相反）
  const newStatus = row[props.statusField] === props.statusActiveValue
      ? props.statusInactiveValue
      : props.statusActiveValue
  const res = await post(`${props.statusUrl}/${row[props.rowKey]}`, {
    status: newStatus,
    lastModifyTime: row.lastModifyTime
  }, { failMsg: '状态更新失败' })
  if (res.isSuccess()) {
    ElMessage.success('状态更新成功')
    fetchData()
    return true
  }
  return false
}

/** 导出：把当前搜索条件和分页参数拼到导出地址上，新开窗口下载 */
const handleExport = () => {
  if (!props.exportUrl) {
    ElMessage.warning('未配置导出接口')
    return
  }
  const params = new URLSearchParams()
  Object.entries(searchForm).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      params.append(key, String(value))
    }
  })
  params.append('page', String(pagination.currentPage))
  params.append('pageSize', String(pagination.pageSize))

  const link = document.createElement('a')
  link.href = `${props.exportUrl}?${params.toString()}`
  link.target = '_blank'
  link.click()
}

/** 组件挂载后自动加载列表 */
onMounted(() => {
  if (props.autoFetch) {
    fetchData()
  }
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
})

// ========== 移动端适配：手机上操作列不固定，跟随表格横向滚动 ==========
const isMobile = ref(false)
const handleResize = () => {
  isMobile.value = window.innerWidth <= 768
}
handleResize()

// 手机上分页去掉「每页条数/跳页」，避免太宽溢出
const paginationLayout = computed(() =>
    isMobile.value ? 'total, prev, pager, next' : 'total, sizes, prev, pager, next, jumper'
)

/**
 * 向外暴露的方法和属性（页面通过 ref 调用）
 */
defineExpose({
  /** 手动加载列表 */
  fetchData,
  /** 当前选中的行 */
  selectedRows,
  /** 分页数据 */
  pagination,
  /** el-table 实例 */
  tableRef,
  /** 清空选择 */
  clearSelection: () => tableRef.value?.clearSelection(),
  /** 获取选中行 */
  getSelectionRows: () => tableRef.value?.getSelectionRows(),
  /** 刷新列表 */
  refresh: () => fetchData(),
})
</script>

<style scoped lang="scss">
.mx-table-container {
  background: #fff;
  padding: 20px;
  border-radius: 4px;

  // 表格列超宽时允许横向滚动（操作列不再固定）
  :deep(.el-table) {
    overflow-x: auto;
  }

  .search-area {
    padding-bottom: 16px;
    border-bottom: 1px solid #ebeef5;
    margin-bottom: 16px;
  }

  .toolbar-area {
    margin-bottom: 16px;

    .toolbar-content {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .toolbar-left,
      .toolbar-right {
        display: flex;
        gap: 8px;
        align-items: center;
      }
    }
  }
}

// 手机端：容器内边距收紧 + 分页换行居中
@media (max-width: 768px) {
  .mx-table-container {
    padding: 10px;

    :deep(.el-pagination) {
      flex-wrap: wrap;
      justify-content: center;
      row-gap: 8px;
    }
  }
}
</style>

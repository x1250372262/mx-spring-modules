# MxTable 表格组件使用指南

## 🎯 组件特性

基于 Bootstrap Table 的功能，在 Vue3 + Element Plus 中复现的通用表格组件，支持:

- ✅ **搜索表单**: 自动生成搜索区域
- ✅ **增删改查**: 配置 URL 即可自动处理
- ✅ **批量操作**: 批量删除、批量导出
- ✅ **权限绑定**: 支持自定义操作按钮
- ✅ **状态切换**: 开关状态修改
- ✅ **树形表格**: 支持父子层级显示
- ✅ **列显示控制**: 带本地存储功能
- ✅ **自定义插槽**: 完全支持自定义渲染

## 📦 基础用法

### 1. 最简单的配置

```vue
<template>
  <mx-table
    :columns="columns"
    :list-url="API_URL"
  />
</template>

<script setup>
const columns = [
  { field: 'name', title: '姓名' },
  { field: 'age', title: '年龄' }
]
</script>
```

### 2. 完整 CRUD 配置

```vue
<template>
  <mx-table
    ref="tableRef"
    :columns="columns"
    :list-url="LIST_URL"
    :create-url="CREATE_URL"
    :update-url="UPDATE_URL"
    :detail-url="DETAIL_URL"
    :delete-url="DELETE_URL"
    :has-search-form="true"
    :search-config="searchConfig"
    :form-config="formConfig"
  />
</template>

<script setup>
const columns = [
  { field: 'name', title: '名称' },
  { field: 'status', title: '状态' }
]

const searchConfig = [
  {
    field: 'name',
    label: '名称',
    type: 'input'
  }
]

const formConfig = [
  {
    field: 'name',
    label: '名称',
    type: 'input',
    required: true
  }
]
</script>
```

## 🔧 Props 配置项

### 基础配置

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| columns | Column[] | [] | 列配置 |
| listUrl | string | '' | 列表接口地址 |
| createUrl | string | '' | 新增接口地址 |
| updateUrl | string | '' | 修改接口地址 |
| detailUrl | string | '' | 详情接口地址 |
| deleteUrl | string | '' | 删除接口地址 |
| statusUrl | string | '' | 状态切换接口地址 |
| exportUrl | string | '' | 导出接口地址 |
| autoFetch | boolean | true | 是否自动加载数据 |
| rowKey | string | 'id' | 行唯一标识字段 |

### 搜索表单

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| hasSearchForm | boolean | false | 是否显示搜索表单 |
| searchConfig | SearchItem[] | [] | 搜索项配置 |

**SearchItem 配置:**

```typescript
interface SearchItem {
  field: string      // 字段名
  label: string      // 标签
  type?: 'input' | 'select' | 'date'  // 类型
  placeholder?: string  // 占位符
  options?: Array<{   // select 选项
    label: string
    value: any
  }>
}
```

### 表单配置

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| formConfig | FormItem[] | [] | 表单项配置 |

**FormItem 配置:**

```typescript
interface FormItem {
  field: string      // 字段名
  label: string      // 标签
  type?: 'input' | 'textarea' | 'select'  // 类型
  placeholder?: string  // 占位符
  required?: boolean    // 是否必填
  options?: Array<{     // select 选项
    label: string
    value: any
  }>
  rules?: any[]        // 验证规则
}
```

### 显示控制

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| showSelection | boolean | true | 是否显示选择框 |
| showOperation | boolean | true | 是否显示操作列 |
| showCreate | boolean | true | 是否显示新增按钮 |
| showUpdate | boolean | true | 是否显示编辑按钮 |
| showDetail | boolean | false | 是否显示详情按钮 |
| showDelete | boolean | true | 是否显示删除按钮 |
| showBatchDelete | boolean | true | 是否显示批量删除 |
| showStatus | boolean | false | 是否显示状态开关 |
| showExport | boolean | false | 是否显示导出按钮 |
| operationWidth | number | 200 | 操作列宽度 |

### 状态相关

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| statusField | string | 'status' | 状态字段名 |
| statusActiveValue | any | 1 | 激活值 |
| statusInactiveValue | any | 0 | 非激活值 |

### 分页配置

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| pageSizes | number[] | [10, 20, 50, 100] | 每页条数选项 |

## 🎨 插槽 (Slots)

### 1. 自定义列渲染

```vue
<mx-table :columns="columns">
  <template #remark="{ row }">
    <el-tag>{{ row.remark }}</el-tag>
  </template>
</mx-table>
```

### 2. 自定义操作列

```vue
<mx-table>
  <template #operation="{ row }">
    <el-button @click="handleEdit(row)">编辑</el-button>
    <el-button @click="handlePermission(row)">权限</el-button>
  </template>
</mx-table>
```

### 3. 自定义表单

```vue
<mx-table :form-config="formConfig">
  <template #form="{ form }">
    <el-form-item label="头像">
      <upload-image v-model="form.avatar" />
    </el-form-item>
  </template>
</mx-table>
```

### 4. 工具栏左侧插槽

```vue
<mx-table>
  <template #toolbar-left>
    <el-button @click="handleImport">导入</el-button>
  </template>
</mx-table>
```

## 📡 事件

所有 Element Plus Table 的事件都支持，通过 `onXxx` 方式传递:

```vue
<mx-table
  @on-sort-change="handleSort"
  @on-selection-change="handleSelection"
/>
```

## 🔍 暴露的方法

```vue
<template>
  <mx-table ref="tableRef" />
</template>

<script setup>
const tableRef = ref()

// 刷新表格
tableRef.value.refresh()

// 手动加载数据
tableRef.value.fetchData(1, 20)

// 清空选择
tableRef.value.clearSelection()

// 获取选中行
const rows = tableRef.value.getSelectionRows()

// 访问 Element Plus Table 实例
tableRef.value.tableRef.toggleRowSelection(row)
</script>
```

## 💡 完整示例

参考 `/src/views/security/role/RoleList.vue`

## 🎯 从 Bootstrap Table 迁移

如果你之前使用过 Bootstrap Table，这个组件的使用方式非常相似:

```javascript
// Bootstrap Table
Table.builder()
  .listUrl('/api/list')
  .createUrl('/api/create')
  .deleteUrl('/api/delete')
  .columns([...])
  .init()

// MxTable (Vue3)
<mx-table
  :list-url="'/api/list'"
  :create-url="'/api/create'"
  :delete-url="'/api/delete'"
  :columns="[...]"
/>
```

## ⚠️ 注意事项

1. **数据格式**: 后端返回的数据格式应为 `{ code: '00000', data: { resultData: [], recordCount: 0 } }`
2. **请求配置**: 默认使用 `isCustomHandle: true` 处理响应
3. **列配置**: columns 是必须的，至少需要配置 field 和 title
4. **唯一标识**: 确保每行有唯一的 id 字段，或通过 rowKey 指定

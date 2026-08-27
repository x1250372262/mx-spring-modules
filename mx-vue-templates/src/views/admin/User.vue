<template>
  <el-card class="user-manage-card" shadow="hover">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :model="searchForm" :inline="true" class="search-form">
        <el-form-item label="用户名">
          <el-input
            v-model="searchForm.username"
            placeholder="请输入用户名"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input
            v-model="searchForm.email"
            placeholder="请输入邮箱"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 工具栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增用户
        </el-button>
        <el-button type="danger" :disabled="selectedRows.length === 0" @click="handleBatchDelete">
          <el-icon><Delete /></el-icon>
          批量删除
        </el-button>
      </div>
      <div class="toolbar-right">
        <el-button @click="handleExport">
          <el-icon><Download /></el-icon>
          导出
        </el-button>
      </div>
    </div>

    <!-- 表格 -->
    <el-table
      :data="users"
      style="width: 100%"
      border
      stripe
      @selection-change="handleSelectionChange"
      v-loading="loading"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column prop="id" label="ID" width="80" align="center" sortable />
      <el-table-column prop="name" label="用户名" min-width="150" show-overflow-tooltip />
      <el-table-column prop="email" label="邮箱" min-width="200" show-overflow-tooltip />
      <el-table-column label="状态" width="100" align="center">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
            {{ scope.row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="center" fixed="right">
        <template #default="scope">
          <el-button size="small" type="primary" link @click="handleEdit(scope.row)">
            编辑
          </el-button>
          <el-button size="small" type="danger" link @click="handleDelete(scope.row)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="pagination.currentPage"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="pagination.total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </el-card>
</template>

<script lang="ts" setup>
import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete, Search, Refresh, Download } from '@element-plus/icons-vue'

const loading = ref(false)
const selectedRows = ref<any[]>([])

const searchForm = reactive({
  username: '',
  email: ''
})

const users = reactive([
  { id: 1, name: '张三', email: 'zhangsan@example.com', status: 1 },
  { id: 2, name: '李四', email: 'lisi@example.com', status: 1 },
  { id: 3, name: '王五', email: 'wangwu@example.com', status: 0 },
])

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 3
})

const handleSearch = () => {
  console.log('搜索:', searchForm)
  ElMessage.success('搜索成功')
}

const handleReset = () => {
  searchForm.username = ''
  searchForm.email = ''
  ElMessage.info('已重置搜索条件')
}

const handleAdd = () => {
  ElMessage.info('新增用户')
}

const handleEdit = (row: any) => {
  ElMessage.info(`编辑用户：${row.name}`)
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    `确定要删除用户 "${row.name}" 吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    ElMessage.success('删除成功')
  }).catch(() => {
    ElMessage.info('已取消删除')
  })
}

const handleBatchDelete = () => {
  ElMessageBox.confirm(
    `确定要删除选中的 ${selectedRows.value.length} 个用户吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    ElMessage.success('批量删除成功')
  }).catch(() => {
    ElMessage.info('已取消删除')
  })
}

const handleExport = () => {
  ElMessage.success('导出成功')
}

const handleSelectionChange = (rows: any[]) => {
  selectedRows.value = rows
}

const handleSizeChange = (val: number) => {
  console.log('每页条数:', val)
}

const handleCurrentChange = (val: number) => {
  console.log('当前页:', val)
}
</script>

<style scoped lang="scss">
.user-manage-card {
  border-radius: 12px;
  margin-bottom: 20px;
  
  :deep(.el-card__header) {
    padding: 20px;
    border-bottom: 1px solid #ebeef5;
  }
}

/* 搜索栏 */
.search-bar {
  padding: 20px 20px 0 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 20px;
  
  .search-form {
    .el-form-item {
      margin-bottom: 20px;
      margin-right: 24px;
    }
  }
}

/* 工具栏 */
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 0 20px;
  
  @media (max-width: 768px) {
    flex-direction: column;
    gap: 12px;
    padding: 0;
  }
  
  .toolbar-left,
  .toolbar-right {
    display: flex;
    gap: 12px;
    
    @media (max-width: 768px) {
      width: 100%;
      justify-content: center;
    }
  }
}

/* 表格 */
.el-table {
  border-radius: 8px;
  overflow: hidden;
  
  :deep(.el-table__header) {
    th {
      background-color: #f5f7fa;
      color: #606266;
      font-weight: 600;
    }
  }
  
  :deep(.el-table__body) {
    tr {
      &:hover {
        background-color: #f5f7fa;
      }
    }
  }
}

/* 分页 */
.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 24px;
  padding: 16px 0;
  
  @media (max-width: 768px) {
    justify-content: center;
  }
}
</style>

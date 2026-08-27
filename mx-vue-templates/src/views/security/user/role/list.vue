<template>
  <div class="user-role-list-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">人员角色列表</h2>
    </div>

    <mx-table
        ref="tableRef"
        :columns="columns"
        :list-url="UserApi.USER_ROLE_LIST"
        :search-params="{ userId }"
        :delete-url="UserApi.USER_ROLE_DELETE"
        :show-detail="false"
        :show-update="false"
        column-storage-key="mx_columns_user_role_list"
        @create="openAddDialog"
    >
    </mx-table>

    <!-- 添加角色弹窗 -->
    <el-dialog
        v-model="addVisible"
        title="添加角色"
        width="500px"
        class="mx-dialog"
        append-to-body
    >
      <el-form :model="addForm" label-width="90px">
        <el-form-item label="角色名称" prop="roleId">
          <el-select v-model="addForm.roleId" placeholder="请选择角色" style="width: 100%">
            <el-option
                v-for="role in roleOptions"
                :key="role.id"
                :label="role.name"
                :value="role.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="addVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="handleAddRole">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import MxTable from '@/components/MxTable.vue'
import { get, post } from '@/util/request'
import { UserApi } from '@/api/security/user'
import { RoleApi } from '@/api/security/role'
import { DateUtils } from '@/util/tool'

// 地址栏的 userId（从 /security/user/role/list?id=xx 进入）
const route = useRoute()
const userId = computed(() => String(route.query.id ?? ''))

const tableRef = ref<InstanceType<typeof MxTable>>()

// 表格列配置
const columns = [
  { field: 'roleName', title: '角色名称', align: 'center' },
  {
    field: 'createTime',
    title: '创建时间',
    align: 'center',
    formatter: (value: any) => DateUtils.formatDate(value)
  },
]

// ========== 角色下拉选项（新增时选） ==========
const roleOptions = ref<any[]>([])
const loadRoleOptions = async () => {
  const res = await get(RoleApi.ROLE_LIST, { page: 1, pageSize: -1 }, { failMsg: '加载角色失败' })
  if (res.isSuccess()) {
    roleOptions.value = res.data.resultData || []
  }
}

// ========== 添加角色弹窗 ==========
const addVisible = ref(false)
const addForm = ref({ roleId: '' })
const submitting = ref(false)

const openAddDialog = () => {
  addForm.value.roleId = ''
  addVisible.value = true
}

const handleAddRole = async () => {
  if (!addForm.value.roleId) {
    ElMessage.warning('请选择角色')
    return
  }
  submitting.value = true
  try {
    const res = await post(`${UserApi.USER_ROLE_CREATE}?userId=${userId.value}`, {
      roleId: addForm.value.roleId
    }, { failMsg: '添加失败' })
    if (res.isSuccess()) {
      ElMessage.success('添加成功')
      addVisible.value = false
      tableRef.value?.refresh()
    }
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadRoleOptions()
})
</script>

<style scoped lang="scss">
</style>

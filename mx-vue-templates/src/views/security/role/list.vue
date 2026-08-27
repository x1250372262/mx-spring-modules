<template>
  <div class="role-list-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">角色管理</h2>
    </div>

    <mx-table
        ref="tableRef"
        :columns="columns"
        :list-url="RoleApi.ROLE_LIST"
        :delete-url="RoleApi.ROLE_DELETE"
        column-storage-key="mx_columns_role_list"
        @create="openCreate"
        @update="openEdit"
        @detail="openDetail"
    >
      <!-- 搜索区：HTML 写死 -->
      <template #search="{ form }">
        <el-form-item label="名称">
          <el-input v-model="form.name" placeholder="请输入名称" clearable />
        </el-form-item>
      </template>

      <!-- 自定义备注列显示 -->
      <template #remark="{ row }">
        <span class="more-text" @click="TextUtils.showMore(row.remark)">{{ TextUtils.truncate(row.remark) }}</span>
      </template>

      <!-- 多余的方法：手写，追加在标准编辑/删除按钮后面 -->
      <template #operation="{ row }">
        <el-button
            link
            type="warning"
            @click="handleEditPermission(row)"
        >
          编辑权限
        </el-button>
      </template>
    </mx-table>

    <!-- ========== 角色新增/编辑/详情弹窗 ========== -->
    <el-dialog
        v-model="dialogVisible"
        :title="title"
        :width="width"
        :close-on-click-modal="false"
        class="mx-dialog"
        destroy-on-close
    >
      <el-form ref="formRef" :model="data" :rules="rules" label-width="90px">
        <el-form-item label="名称" prop="name" :error="errors.name">
          <el-input v-model="data.name" :readonly="readonly" placeholder="请输入名称" />
        </el-form-item>
        <el-form-item label="备注" prop="remark" :error="errors.remark">
          <el-input v-model="data.remark" :readonly="readonly" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button v-if="!readonly" type="primary" :loading="submitting" @click="submit(() => tableRef?.refresh())">
            保存
          </el-button>
          <el-button @click="dialogVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 编辑权限弹窗（独立功能，手写） -->
    <el-dialog
        v-model="permissionDialogVisible"
        title="编辑权限"
        width="700px"
        class="mx-dialog"
    >
      <!-- 分组穿梭框：左侧未分配（按分组），右侧已分配（按分组） -->
      <div class="permission-transfer">
        <!-- 左侧：未分配 -->
        <div class="transfer-panel">
          <div class="panel-header">
            <span class="panel-title">未分配</span>
            <el-input v-model="leftFilter" placeholder="搜索权限" size="small" clearable class="panel-search" />
          </div>
          <div class="panel-body">
            <div v-for="group in unassignedGroups" :key="group.groupName" class="group-block">
              <el-checkbox
                  class="group-title"
                  :model-value="leftGroupAllChecked(group)"
                  :indeterminate="leftGroupIndeterminate(group)"
                  @change="(val: any) => onLeftGroupChange(group, val)"
              >
                {{ group.groupName }}
              </el-checkbox>
              <el-checkbox-group v-model="leftChecked">
                <el-checkbox
                    v-for="perm in group.permissions"
                    :key="perm.code"
                    :value="perm.code"
                    class="group-item"
                >
                  {{ perm.name }}
                </el-checkbox>
              </el-checkbox-group>
            </div>
            <div v-if="unassignedGroups.length === 0" class="panel-empty">暂无未分配的权限</div>
          </div>
        </div>

        <!-- 中间：移动按钮（圆形箭头） -->
        <div class="transfer-buttons">
          <el-button
              type="primary"
              circle
              title="添加到已分配"
              :disabled="leftChecked.length === 0"
              @click="moveToRight"
          >
            <el-icon><ArrowRight /></el-icon>
          </el-button>
          <el-button
              type="primary"
              circle
              title="移回未分配"
              :disabled="rightChecked.length === 0"
              @click="moveToLeft"
          >
            <el-icon><ArrowLeft /></el-icon>
          </el-button>
        </div>

        <!-- 右侧：已分配 -->
        <div class="transfer-panel">
          <div class="panel-header">
            <span class="panel-title">已分配</span>
            <el-input v-model="rightFilter" placeholder="搜索权限" size="small" clearable class="panel-search" />
          </div>
          <div class="panel-body">
            <div v-for="group in assignedGroups" :key="group.groupName" class="group-block">
              <el-checkbox
                  class="group-title"
                  :model-value="rightGroupAllChecked(group)"
                  :indeterminate="rightGroupIndeterminate(group)"
                  @change="(val: any) => onRightGroupChange(group, val)"
              >
                {{ group.groupName }}
              </el-checkbox>
              <el-checkbox-group v-model="rightChecked">
                <el-checkbox
                    v-for="perm in group.permissions"
                    :key="perm.code"
                    :value="perm.code"
                    class="group-item"
                >
                  {{ perm.name }}
                </el-checkbox>
              </el-checkbox-group>
            </div>
            <div v-if="assignedGroups.length === 0" class="panel-empty">暂无已分配的权限</div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="permissionDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="permissionSubmitting" @click="handleSubmitPermission">
          {{ permissionSubmitting ? '提交中...' : '确定' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import MxTable from '@/components/MxTable.vue'
import { get, post } from '@/util/request'
import { RoleApi } from '@/api/security/role'
import { useMxCrud } from '@/composables/useMxCrud'
import { TextUtils, DateUtils } from '@/util/tool'

// 表格列配置（纯数据）
const columns = [
  { field: 'name', title: '名称', align: 'center' },
  {
    field: 'remark',
    title: '备注',
    align: 'center'
  },
  {
    field: 'createTime',
    title: '创建时间',
    align: 'center',
    formatter: (value: any) => DateUtils.formatDate(value)
  },
]

const tableRef = ref<InstanceType<typeof MxTable>>()

// ========== 角色新增/编辑/详情 ==========
// 解构出 useMxCrud 的 ref，模板里直接用顶层变量（ref 自动解包，赋值也正确）
const {
  data, dialogVisible, readonly, isEdit, submitting, title, width,
  formRef, rules, errors,
  openCreate, openEdit, openDetail, submit,
} = useMxCrud({
  title: '角色',
  detailUrl: RoleApi.ROLE_DETAIL,
  createUrl: RoleApi.ROLE_CREATE,
  updateUrl: RoleApi.ROLE_UPDATE,
  types: {
    createTime: 'datetime',   // 回填时时间戳自动转显示字符串
  },
  rules: {
    name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  },
})

// ========== 编辑权限弹窗（独立功能，手写） ==========
const permissionDialogVisible = ref(false)
const currentRoleId = ref('')
const selectedPermissions = ref<string[]>([])
const permissionGroups = ref<any[]>([])
const permissionSubmitting = ref(false)

// 左侧（未分配）搜索关键字
const leftFilter = ref('')
// 右侧（已分配）搜索关键字
const rightFilter = ref('')

// 权限是否匹配搜索关键字（按名称或编码）
const matchesFilter = (perm: any, keyword: string) => {
  if (!keyword) {
    return true
  }
  const kw = keyword.trim().toLowerCase()
  return perm.name.toLowerCase().includes(kw) || perm.code.toLowerCase().includes(kw)
}

// 未分配的权限（按分组，排除已选中的，再按搜索过滤）
const unassignedGroups = computed(() => {
  return permissionGroups.value
      .map((group: any) => ({
        groupName: group.groupName,
        permissions: (group.permissionVOList || []).filter(
            (perm: any) => !selectedPermissions.value.includes(perm.code) && matchesFilter(perm, leftFilter.value),
        ),
      }))
      .filter((g: any) => g.permissions.length > 0)
})

// 已分配的权限（按分组，保留已选中的，再按搜索过滤）
const assignedGroups = computed(() => {
  return permissionGroups.value
      .map((group: any) => ({
        groupName: group.groupName,
        permissions: (group.permissionVOList || []).filter(
            (perm: any) => selectedPermissions.value.includes(perm.code) && matchesFilter(perm, rightFilter.value),
        ),
      }))
      .filter((g: any) => g.permissions.length > 0)
})

// 左侧（未分配）勾选中的权限 code
const leftChecked = ref<string[]>([])
// 右侧（已分配）勾选中的权限 code
const rightChecked = ref<string[]>([])

// 左侧分组是否全选
const leftGroupAllChecked = (group: any): boolean => {
  const codes = group.permissions.map((p: any) => p.code)
  return codes.length > 0 && codes.every((c: string) => leftChecked.value.includes(c))
}

// 左侧分组是否部分选中（半选）
const leftGroupIndeterminate = (group: any): boolean => {
  const codes = group.permissions.map((p: any) => p.code)
  const count = codes.filter((c: string) => leftChecked.value.includes(c)).length
  return count > 0 && count < codes.length
}

// 点击左侧分组标题：全选 / 取消全选该分组
const onLeftGroupChange = (group: any, checked: boolean) => {
  const codes = group.permissions.map((p: any) => p.code)
  if (checked) {
    leftChecked.value = [...new Set([...leftChecked.value, ...codes])]
  } else {
    leftChecked.value = leftChecked.value.filter((c: string) => !codes.includes(c))
  }
}

// 右侧分组是否全选
const rightGroupAllChecked = (group: any): boolean => {
  const codes = group.permissions.map((p: any) => p.code)
  return codes.length > 0 && codes.every((c: string) => rightChecked.value.includes(c))
}

// 右侧分组是否部分选中（半选）
const rightGroupIndeterminate = (group: any): boolean => {
  const codes = group.permissions.map((p: any) => p.code)
  const count = codes.filter((c: string) => rightChecked.value.includes(c)).length
  return count > 0 && count < codes.length
}

// 点击右侧分组标题：全选 / 取消全选该分组
const onRightGroupChange = (group: any, checked: boolean) => {
  const codes = group.permissions.map((p: any) => p.code)
  if (checked) {
    rightChecked.value = [...new Set([...rightChecked.value, ...codes])]
  } else {
    rightChecked.value = rightChecked.value.filter((c: string) => !codes.includes(c))
  }
}

// 勾选的未分配权限移到右侧（加入已分配）
const moveToRight = () => {
  selectedPermissions.value = [...selectedPermissions.value, ...leftChecked.value]
  leftChecked.value = []
}

// 勾选的已分配权限移到左侧（从已分配移除）
const moveToLeft = () => {
  selectedPermissions.value = selectedPermissions.value.filter((code) => !rightChecked.value.includes(code))
  rightChecked.value = []
}

// 加载权限列表
const loadPermissionGroups = async () => {
  const res = await get(RoleApi.PERMISSION_SELECT, {}, { failMsg: '加载权限失败' })
  if (res.isSuccess()) {
    permissionGroups.value = res.data
  }
}

// 编辑权限
const handleEditPermission = async (row: any) => {
  currentRoleId.value = row.id
  permissionDialogVisible.value = true
  selectedPermissions.value = []
  leftChecked.value = []
  rightChecked.value = []
  leftFilter.value = ''
  rightFilter.value = ''

  const res = await get(RoleApi.ROLE_PERMISSION_LIST, { id: row.id }, { failMsg: '加载权限失败' })
  if (res.isSuccess()) {
    selectedPermissions.value = res.data.permissions || []
  }
}

// 提交权限
const handleSubmitPermission = async () => {
  permissionSubmitting.value = true
  try {
    const res = await post(RoleApi.ROLE_PERMISSION_BIND, {
      id: currentRoleId.value,
      permissions: selectedPermissions.value
    }, { failMsg: '设置失败' })
    if (res.isSuccess()) {
      ElMessage.success('权限设置成功')
      permissionDialogVisible.value = false
      tableRef.value?.refresh()
    }
  } finally {
    permissionSubmitting.value = false
  }
}

onMounted(() => {
  loadPermissionGroups()
})
</script>

<style scoped lang="scss">
// ========== 分组穿梭框 ==========
.permission-transfer {
  display: flex;
  gap: 12px;
  justify-content: center;

  // 单个面板（未分配 / 已分配）
  .transfer-panel {
    display: flex;
    flex-direction: column;
    width: 240px;
    border: 1px solid #dcdfe6;
    border-radius: 4px;
    overflow: hidden;

    // 面板标题 + 搜索框
    .panel-header {
      padding: 10px 12px;
      background: #f5f7fa;
      border-bottom: 1px solid #ebeef5;

      .panel-title {
        display: block;
        font-weight: 600;
        margin-bottom: 6px;
      }

      .panel-search {
        width: 100%;
      }
    }

    // 面板内容（固定高度，超出滚动）
    .panel-body {
      height: 380px;
      overflow-y: auto;
      padding: 8px;

      // 分组块
      .group-block {
        margin-bottom: 8px;

        .group-title {
          margin-bottom: 2px;

          :deep(.el-checkbox__label) {
            font-size: 12px;
            font-weight: 600;
            color: #909399;
          }
        }

        .group-item {
          display: flex;
          width: 100%;
          height: 32px;
          margin-right: 0;
          padding-left: 8px;
        }
      }

      .panel-empty {
        color: #c0c4cc;
        text-align: center;
        padding: 40px 0;
      }
    }
  }

  // 中间移动按钮
  .transfer-buttons {
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    gap: 12px;

    // 覆盖 el-button 相邻的默认 margin-left，避免第二个按钮向右偏移
    .el-button + .el-button {
      margin-left: 0;
    }
  }
}
</style>

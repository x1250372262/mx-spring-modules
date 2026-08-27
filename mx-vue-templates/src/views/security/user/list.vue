<template>
  <div class="role-list-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">人员管理</h2>
    </div>

    <mx-table
        ref="tableRef"
        :columns="columns"
        :list-url="UserApi.USER_LIST"
        :delete-url="UserApi.USER_DELETE"
        :status-url="UserApi.USER_STATUS"
        status-field="disableStatus"
        :status-active-value="0"
        :status-inactive-value="1"
        column-storage-key="mx_columns_user_list"
        :show-batch-delete="false"
        :show-update="false"
        :show-delete="false"
        @create="handleOpenCreate"
    >
      <!-- 搜索区：HTML 写死 -->
      <template #search="{ form }">
        <el-form-item label="用户名">
          <el-input v-model="form.userName" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="form.realName" placeholder="请输入真实姓名" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.disableStatus" placeholder="请选择状态" clearable style="width: 150px;">
            <el-option label="启用" value="0" />
            <el-option label="禁用" value="1" />
          </el-select>
        </el-form-item>
      </template>

      <!-- 多余的方法：手写，追加在标准编辑/删除按钮后面 -->
      <template #operation="{ row }">
        <el-button link type="primary" @click="resetPassword(row)" >
          重置密码
        </el-button>
        <el-button link type="warning" @click="toRoleList(row)" >
          角色列表
        </el-button>
      </template>
    </mx-table>

    <!-- ========== 新增人员 ========== -->
    <el-dialog
        v-model="dialogVisible"
        :title="title"
        :width="width"
        :close-on-click-modal="false"
        class="mx-dialog"
        destroy-on-close
    >
      <el-form ref="formRef" :model="data" :rules="rules" label-width="90px">
        <el-form-item label="用户名" prop="userName" :error="errors.userName">
          <el-input v-model="data.userName" :readonly="readonly" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName" :error="errors.realName">
          <el-input v-model="data.realName" :readonly="readonly" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="mobile" :error="errors.mobile">
          <el-input v-model="data.mobile" :readonly="readonly" maxlength="11" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="头像" prop="photoUri" :error="errors.photoUri">
          <upload-image
              v-model="avatarArray"
              mode="single"
              :limit="1"
              shape="circle"
              width="100px"
              height="100px"
              @success="handleAvatarUploadSuccess"
          />
        </el-form-item>
        <el-form-item label="密码" prop="password" :error="errors.password">
          <el-input
              v-model="data.password"
              type="password"
              show-password
              :readonly="readonly"
              placeholder="请输入密码"
          />
        </el-form-item>
        <el-form-item label="性别" prop="gender" :error="errors.gender">
          <el-radio-group v-model="data.gender" :disabled="readonly">
            <el-radio :value="1">男</el-radio>
            <el-radio :value="2">女</el-radio>
          </el-radio-group>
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
  </div>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted } from 'vue'
import {ElMessage, ElMessageBox} from 'element-plus'
import MxTable from '@/components/MxTable.vue'
import UploadImage from '@/components/UploadImage.vue'
import { post } from '@/util/request'
import { UserApi } from '@/api/security/user'
import { useMxCrud } from '@/composables/useMxCrud'
import { DateUtils } from '@/util/tool'
import router from "@/router";

// 表格列配置（纯数据）
const columns = [
  { field: 'photoUri', title: '头像', align: 'center', type: 'image' as const },
  {
    field: 'userName',
    title: '用户名',
    align: 'center'
  },
  {
    field: 'realName',
    title: '姓名',
    align: 'center'
  },
  {
    field: 'disableStatus',
    title: '状态',
    align: 'center',
    type: 'switch' as const
  },
  {
    field: 'loginLockStatus',
    title: '冻结状态',
    align: 'center',
    formatter: (value: any) => {
      if (value === 0) {
        return '正常'
      }
      if (value === 1) {
        return '冻结'
      }
      return '未知'
    }
  },
  {
    field: 'roleName',
    title: '角色名称',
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
  data, dialogVisible, readonly, submitting, title, width,
  rules, errors,openCreate, submit,
} = useMxCrud({
  title: '人员',
  detailUrl: UserApi.USER_DETAIL,
  createUrl: UserApi.USER_CREATE,
  types: {
    password: 'password',   // 提交时 md5，编辑留空不提交
  },
  rules: {
    userName: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
    realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
    mobile: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
    password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
    gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  },
})

// ========== 头像上传 ==========
const avatarArray = ref<string[]>([])
const handleAvatarUploadSuccess = (url: string) => {
  data.photoUri = url
}

// 打开新增：清空头像
const handleOpenCreate = () => {
  avatarArray.value = []
  openCreate()
}

// 重置密码：确认后调重置接口，密码重置为 123456
const resetPassword = (row: any) => {
  ElMessageBox.confirm(
      '是否确定重置密码？<span class="text-danger">默认为123456</span>',
      '重置密码?',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        customClass: 'mx-confirm',
        closeOnClickModal: false,
        dangerouslyUseHTMLString: true,
      }
  ).then(async () => {
    const res = await post(`${UserApi.USER_RESET_PASSWORD}/${row.id}`, {
      lastModifyTime: row.lastModifyTime
    }, { failMsg: '重置失败' })
    if (res.isSuccess()) {
      ElMessage.success('重置密码成功')
      tableRef.value?.refresh()
    }
  }).catch(() => {})
}
// 跳转到该用户的角色列表页，带 user id
const toRoleList = (row: any) => {
  router.push({
    path: '/security/user/role/list',
    query: { id: row.id }
  })
}
onMounted(() => {
})
</script>

<style scoped lang="scss">
</style>

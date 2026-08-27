<template>
  <el-card class="password-card">
    <template #header>
      <div class="card-header">
        <h3>修改密码</h3>
      </div>
    </template>

    <div class="password-content">
      <el-form :model="formData" :rules="rules" ref="passwordForm"
               class="password-form" label-position="top">

        <el-form-item label="旧密码" prop="oldPassword" required>
          <el-input
              v-model="formData.oldPassword"
              type="password"
              placeholder="请输入原密码"
              show-password
          />
        </el-form-item>

        <el-form-item label="新密码" prop="newPassword" required>
          <el-input
              v-model="formData.newPassword"
              type="password"
              placeholder="请输入新密码"
              show-password
          />
        </el-form-item>

        <el-form-item label="确认新密码" prop="rePassword" required>
          <el-input
              v-model="formData.rePassword"
              type="password"
              placeholder="请再次输入新密码"
              show-password
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="updatePassword" :loading="submitting">
            {{ submitting ? '修改中...' : '确认修改' }}
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </el-card>
</template>

<script lang="ts" setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { SecurityApi } from '@/api/security/security'
import { useAuthStore } from '@/stores/auth'
import { post } from "@/util/request"
import CryptoJS from "crypto-js"
import router from "@/router";

const authStore = useAuthStore()
const passwordForm = ref<any>(null)
const submitting = ref(false) // 控制提交按钮状态
const formData = reactive({
  oldPassword: '',
  newPassword: '',
  rePassword: '',
})

const rules = reactive({
  oldPassword: [
    { required: true, message: '原密码不能为空', trigger: 'blur' },
  ],
  newPassword: [
    { required: true, message: '新密码不能为空', trigger: 'blur' },
  ],
  rePassword: [
    { required: true, message: '确认新密码不能为空', trigger: 'blur' },
  ]
})

// 更新密码
const updatePassword = async () => {
  const valid = await passwordForm.value.validate().catch(() => false)
  if (!valid) {
    return
  }

  submitting.value = true
  const encryptedForm = {
    oldPassword:  CryptoJS.MD5(formData.oldPassword).toString(),
    newPassword: CryptoJS.MD5(formData.newPassword).toString(),
    rePassword: CryptoJS.MD5(formData.rePassword).toString()
  }

  try {
    const res = await post(SecurityApi.ADMIN_UPDATE_PASSWORD, encryptedForm, { failMsg: '更新失败' })
    if (res.isSuccess()) {
      ElMessage.success('密码修改成功，请重新登录')
      setTimeout(() => {
        authStore.logout()
        router.push("/security/login_view")
      }, 500)
    }
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped lang="scss">
.password-card {
  border-radius: 4px;

  :deep(.el-card__header) {
    padding: 16px 20px;
    border-bottom: 1px solid #e8eaec;
    background-color: #fff;

    .card-header {
      h3 {
        margin: 0;
        font-size: 16px;
        font-weight: 500;
        color: #1d2129;
        line-height: 24px;
      }
    }
  }

  :deep(.el-card__body) {
    padding: 24px 20px;
  }
}

.password-content {
  max-width: 500px;
  margin: 0 auto;
}

.password-form {
  .el-form-item {
    margin-bottom: 20px;

    :deep(.el-form-item__label) {
      font-weight: 500;
      color: #1d2129;
      margin-bottom: 8px;
      font-size: 14px;
    }
  }

  .el-input {
    width: 100%;
  }

  .el-button {
    min-width: 120px;
    height: 36px;
    font-size: 14px;
  }
}

@media (max-width: 768px) {
  .password-card {
    margin: 12px;
  }
}
</style>

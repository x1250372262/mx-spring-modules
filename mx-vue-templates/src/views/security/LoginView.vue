<template>
  <div class="login-page">
    <el-card class="login-box">
      <h2 class="title">后台管理系统</h2>

      <el-form
          :model="form"
          :rules="rules"
          ref="loginFormRef"
          class="login-form"
          @submit.prevent
      >
        <!-- 用户名 -->
        <el-form-item prop="userName">
          <el-input
              v-model="form.userName"
              placeholder="用户名"
              size="large"
          >
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <!-- 密码 -->
        <el-form-item prop="password">
          <el-input
              v-model="form.password"
              type="password"
              placeholder="密码"
              size="large"
              show-password
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <!-- 记住密码 -->
        <el-checkbox v-model="rememberMe" class="remember-checkbox">
          记住用户名和密码
        </el-checkbox>

        <!-- 登录按钮 -->
        <el-button type="primary" class="login-btn" @click="handleLogin">
          登录
        </el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script lang="ts" setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { post } from '@/util/request'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from "element-plus"
import CryptoJS from 'crypto-js'
import { useAuthStore } from '@/stores/auth'
import { useTokenStore } from '@/stores/token'
import { RememberManager } from '@/util/remember'
import { SecurityApi } from "@/api/security/security"

const router = useRouter()
const loginFormRef = ref<any>(null)
const form = reactive({ userName: '', password: '' })
const rememberMe = ref(false)

// 获取 store 实例
const authStore = useAuthStore()
const tokenStore = useTokenStore()

const rules = reactive({
  userName: [
    { required: true, message: '用户名不能为空', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '密码不能为空', trigger: 'blur' },
  ]
})

onMounted(() => {
  const data = RememberManager.get()
  if (data) {
    form.userName = data.userName
    form.password = data.password
    rememberMe.value = true
  }
})

const handleLogin = () => {
  loginFormRef.value.validate(async (valid: boolean) => {
    if (!valid) {
      return
    }
    const encryptedForm = {
      userName: form.userName,
      password: CryptoJS.MD5(form.password).toString()
    }
    const res = await post(SecurityApi.ADMIN_LOGIN, encryptedForm, {
      loadingText: '登录中...',
      isToken: false,
      failMsg: '登录失败',
    })
    if (res.isSuccess()) {
      // 使用 Pinia Store 管理登录状态
      authStore.login(res.data)

      // 保存 token（只需要 accessToken）
      tokenStore.setToken({
        accessToken: res.data.tokenValue,
        expiresIn: res.data.tokenTimeout
      })

      ElMessage.success("登录成功")

      // 处理记住密码
      if (rememberMe.value) {
        RememberManager.set({ userName: form.userName, password: form.password })
      } else {
        RememberManager.remove()
      }
      setTimeout(() => (router.push({ path: '/admin/home' })), 1000)
    }

  })
}
</script>

<style scoped>
.login-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-image: url('@/assets/images/login_bg.jpg');
    background-size: cover;
    background-position: center;
    opacity: 0.15;
    z-index: 0;
  }
}

.login-box {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 420px;
  padding: 40px 32px;
  text-align: center;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(10px);
  animation: slideUp 0.5s ease-out;
  
  @media (max-width: 768px) {
    padding: 32px 24px;
    margin: 20px;
  }
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.title {
  margin-bottom: 32px;
  color: #303133;
  font-weight: 600;
  font-size: 28px;
  letter-spacing: 1px;
  
  @media (max-width: 768px) {
    font-size: 24px;
    margin-bottom: 24px;
  }
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.el-form-item {
  margin-bottom: 0;
  min-height: 50px;
  display: flex;
  flex-direction: column;
  justify-content: flex-start;
}

.el-input {
  :deep(.el-input__wrapper) {
    height: 50px;
    border-radius: 8px;
    box-shadow: 0 0 0 1px #dcdfe6 inset;
    transition: all 0.3s;
    
    &:hover {
      box-shadow: 0 0 0 1px #c0c4cc inset;
    }
    
    &.is-focus {
      box-shadow: 0 0 0 1px #007bff inset;
    }
  }
  
  :deep(.el-input__inner) {
    font-size: 15px;
  }
}

.el-form-item__error {
  font-size: 12px;
  margin-top: 6px;
  line-height: 1.4;
  color: #f56c6c;
}

.login-btn {
  width: 100%;
  height: 50px;
  font-size: 16px;
  font-weight: 500;
  margin-top: 8px;
  border-radius: 8px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
  }
  
  &:active {
    transform: translateY(0);
  }
}

.remember-checkbox {
  margin-bottom: 8px;
  font-size: 14px;
  color: #606266;
  display: flex;
  justify-content: flex-start;
  
  :deep(.el-checkbox__label) {
    font-size: 14px;
  }
}
</style>

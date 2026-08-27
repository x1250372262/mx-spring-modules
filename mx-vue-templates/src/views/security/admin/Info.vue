<template>
  <el-card class="info-card">
    <template #header>
      <div class="card-header">
        <h3>个人信息</h3>
      </div>
    </template>

    <div v-loading="loading" element-loading-text="加载中..." class="info-content">
      <el-form :model="formData" class="info-form" label-position="top">
        <!-- 单图头像上传 -->
        <el-form-item label="头像">
          <upload-image
              v-model="avatarArray"
              mode="single"
              :limit="1"
              :shape="'circle'"
              :width="'100px'"
              :height="'100px'"
              @success="handleAvatarUploadSuccess"
          />
        </el-form-item>

        <el-form-item label="用户名">
          <el-input v-model="formData.userName" disabled placeholder="用户名不可修改"/>
        </el-form-item>

        <el-form-item label="真实姓名" required>
          <el-input v-model="formData.realName" placeholder="请输入真实姓名"/>
        </el-form-item>

        <el-form-item label="手机号" required>
          <el-input v-model="formData.mobile" placeholder="请输入手机号" maxlength="11"/>
        </el-form-item>

        <el-form-item label="性别" required>
          <el-radio-group v-model="formData.gender">
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="updateBasicInfo" :loading="submitting">
            {{ submitting ? '更新中...' : '更新基本信息' }}
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </el-card>
</template>

<script lang="ts" setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { SecurityApi } from '@/api/security/security'
import UploadImage from '@/components/UploadImage.vue'
import { useAuthStore } from '@/stores/auth'
import { post, get } from "@/util/request"

const authStore = useAuthStore()

const loading = ref(true) // 控制页面加载状态
const submitting = ref(false) // 控制提交按钮状态

const formData = reactive({
  photoUri: '', // 后端头像 URL
  userName: '',
  realName: '',
  mobile: '',
  gender: 0,
})

// avatarArray 用于 UploadImage 单图双向绑定
const avatarArray = ref<string[]>([])

// 上传成功回调
const handleAvatarUploadSuccess = (url: string) => {
  formData.photoUri = url
}

// 更新基本信息
const updateBasicInfo = async () => {
  submitting.value = true
  try {
    const res = await post(SecurityApi.ADMIN_INFO_UPDATE, formData, { failMsg: '更新失败' })
    if (res.isSuccess()) {
      authStore.updateUser(res.data)
      ElMessage.success('基本信息更新成功')
    }
  } finally {
    submitting.value = false
  }
}

// 页面初始化请求
onMounted(async () => {
  loading.value = true
  try {
    const res = await get(SecurityApi.ADMIN_INFO, {}, { failMsg: '请求失败' })
    if (res.isSuccess()) {
      Object.assign(formData, res.data)
      // 初始化头像数组
      if (res.data.photoUri) {
        avatarArray.value = [res.data.photoUri]
      }
    }
  } finally {
    loading.value = false
  }
})
</script>

<style scoped lang="scss">
.info-card {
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

.info-content {
  max-width: 600px;
  margin: 0 auto;
}

.info-form {
  .el-form-item {
    margin-bottom: 20px;

    :deep(.el-form-item__label) {
      font-weight: 500;
      color: #1d2129;
      margin-bottom: 8px;
      font-size: 14px;
    }
  }

  .el-input,
  .el-radio-group {
    width: 100%;
  }

  .el-button {
    min-width: 120px;
    height: 36px;
    font-size: 14px;
  }
}

@media (max-width: 768px) {
  .info-card {
    margin: 12px;
  }
}
</style>

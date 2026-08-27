<template>
  <el-card class="settings-card" shadow="hover">
    <template #header>
      <div class="card-header">
        <el-icon><Setting /></el-icon>
        <span>系统设置</span>
      </div>
    </template>

    <el-form :model="settings" label-width="140px" class="settings-form">
      <!-- 基础设置 -->
      <div class="form-section">
        <h3 class="section-title">基础设置</h3>
        
        <el-form-item label="网站名称">
          <el-input 
            v-model="settings.siteName" 
            placeholder="请输入网站名称"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="网站描述">
          <el-input
            v-model="settings.description"
            type="textarea"
            :rows="3"
            placeholder="请输入网站描述"
          />
        </el-form-item>
        
        <el-form-item label="后台主题色">
          <el-color-picker v-model="settings.themeColor" show-alpha />
        </el-form-item>
        
        <el-form-item label="系统 Logo">
          <el-upload
            class="logo-uploader"
            action="#"
            :show-file-list="false"
            :auto-upload="false"
          >
            <el-avatar 
              v-if="settings.logoUrl" 
              :size="80" 
              :src="settings.logoUrl"
              shape="square"
            />
            <el-icon v-else size="40" color="#8c939d"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </div>

      <!-- 安全设置 -->
      <div class="form-section">
        <h3 class="section-title">安全设置</h3>
        
        <el-form-item label="会话超时时间">
          <el-select v-model="settings.sessionTimeout" style="width: 200px">
            <el-option label="30 分钟" :value="30" />
            <el-option label="1 小时" :value="60" />
            <el-option label="2 小时" :value="120" />
            <el-option label="4 小时" :value="240" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="登录验证">
          <el-switch v-model="settings.requireCaptcha" active-text="开启" inactive-text="关闭" />
        </el-form-item>
        
        <el-form-item label="密码策略">
          <el-checkbox-group v-model="settings.passwordPolicy">
            <el-checkbox label="length">长度至少 8 位</el-checkbox>
            <el-checkbox label="complexity">包含大小写字母和数字</el-checkbox>
            <el-checkbox label="special">包含特殊字符</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </div>

      <!-- 通知设置 -->
      <div class="form-section">
        <h3 class="section-title">通知设置</h3>
        
        <el-form-item label="邮件通知">
          <el-switch v-model="settings.emailNotification" active-text="开启" inactive-text="关闭" />
        </el-form-item>
        
        <el-form-item label="短信通知">
          <el-switch v-model="settings.smsNotification" active-text="开启" inactive-text="关闭" />
        </el-form-item>
      </div>

      <!-- 提交按钮 -->
      <el-form-item>
        <el-button type="primary" @click="saveSettings" :loading="saving">
          <el-icon><Check /></el-icon>
          保存设置
        </el-button>
        <el-button @click="resetSettings">
          <el-icon><Refresh /></el-icon>
          重置
        </el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script lang="ts" setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Setting, Plus, Check, Refresh } from '@element-plus/icons-vue'

const saving = ref(false)

const settings = reactive({
  siteName: '后台管理系统',
  description: '高效、简洁的后台管理系统',
  themeColor: '#409EFF',
  logoUrl: '',
  sessionTimeout: 60,
  requireCaptcha: true,
  passwordPolicy: ['length', 'complexity'],
  emailNotification: true,
  smsNotification: false
})

const saveSettings = async () => {
  saving.value = true
  // 模拟保存
  setTimeout(() => {
    saving.value = false
    ElMessage.success('设置保存成功')
  }, 1000)
}

const resetSettings = () => {
  settings.siteName = '后台管理系统'
  settings.description = '高效、简洁的后台管理系统'
  settings.themeColor = '#409EFF'
  settings.sessionTimeout = 60
  settings.requireCaptcha = true
  settings.passwordPolicy = ['length', 'complexity']
  settings.emailNotification = true
  settings.smsNotification = false
  ElMessage.info('已重置为默认设置')
}
</script>

<style scoped lang="scss">
.settings-card {
  border-radius: 12px;
  max-width: 900px;
  margin: 0 auto;
  
  .card-header {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 18px;
    font-weight: 600;
    color: #303133;
    
    .el-icon {
      color: #007bff;
      font-size: 20px;
    }
  }
}

.settings-form {
  padding: 20px 0;
}

.form-section {
  margin-bottom: 32px;
  padding-bottom: 32px;
  border-bottom: 1px solid #ebeef5;
  
  &:last-of-type {
    border-bottom: none;
    margin-bottom: 0;
    padding-bottom: 0;
  }
  
  .section-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
    margin: 0 0 20px 0;
    padding-left: 12px;
    border-left: 4px solid #007bff;
  }
}

.el-form-item {
  margin-bottom: 24px;
  
  :deep(.el-form-item__label) {
    font-weight: 500;
    color: #606266;
  }
}

.logo-uploader {
  :deep(.el-upload) {
    border: 2px dashed #dcdfe6;
    border-radius: 8px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: all 0.3s;
    width: 100px;
    height: 100px;
    display: flex;
    align-items: center;
    justify-content: center;
    
    &:hover {
      border-color: #007bff;
      background-color: #f5f7fa;
    }
  }
}

.el-checkbox-group {
  display: flex;
  flex-direction: column;
  gap: 12px;
  
  :deep(.el-checkbox) {
    margin-right: 0;
  }
}

.el-button {
  min-width: 120px;
}
</style>

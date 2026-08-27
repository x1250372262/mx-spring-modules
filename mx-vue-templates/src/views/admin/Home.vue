<template>
  <div class="dashboard-container">
    <!-- 欢迎横幅 -->
    <div class="welcome-banner">
      <div class="banner-content">
        <h2 class="welcome-title">欢迎回来，{{ authStore.user?.realName || '管理员' }}</h2>
        <p class="welcome-subtitle">今天也是充满活力的一天！</p>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card user-card" shadow="hover">
          <div class="card-header">
            <div class="icon-wrapper">
              <el-icon size="32"><User /></el-icon>
            </div>
            <span class="card-label">用户总数</span>
          </div>
          <div class="card-value">1,234</div>
          <div class="card-trend positive">
            <el-icon><Top /></el-icon>
            <span>较昨日 +12%</span>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card view-card" shadow="hover">
          <div class="card-header">
            <div class="icon-wrapper">
              <el-icon size="32"><View /></el-icon>
            </div>
            <span class="card-label">今日访问</span>
          </div>
          <div class="card-value">5,678</div>
          <div class="card-trend positive">
            <el-icon><Top /></el-icon>
            <span>较昨日 +8.5%</span>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card order-card" shadow="hover">
          <div class="card-header">
            <div class="icon-wrapper">
              <el-icon size="32"><ShoppingCart /></el-icon>
            </div>
            <span class="card-label">待处理订单</span>
          </div>
          <div class="card-value">23</div>
          <div class="card-trend negative">
            <el-icon><Bottom /></el-icon>
            <span>较昨日 -3%</span>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card message-card" shadow="hover">
          <div class="card-header">
            <div class="icon-wrapper">
              <el-icon size="32"><Bell /></el-icon>
            </div>
            <span class="card-label">系统消息</span>
          </div>
          <div class="card-value">12</div>
          <div class="card-trend">
            <span>5 条未读</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快捷操作 -->
    <el-row :gutter="20" class="quick-actions">
      <el-col :xs="24" :md="12">
        <el-card class="action-card" shadow="hover">
          <template #header>
            <div class="card-title">
              <el-icon><Grid /></el-icon>
              <span>快捷操作</span>
            </div>
          </template>
          <el-row :gutter="16">
            <el-col :xs="12" :sm="8" v-for="(action, index) in quickActions" :key="index">
              <div class="action-item" @click="action.onClick">
                <div class="action-icon" :style="{ background: action.color }">
                  <el-icon size="24"><component :is="action.icon" /></el-icon>
                </div>
                <span class="action-label">{{ action.label }}</span>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>

      <el-col :xs="24" :md="12">
        <el-card class="action-card" shadow="hover">
          <template #header>
            <div class="card-title">
              <el-icon><Document /></el-icon>
              <span>最近动态</span>
            </div>
          </template>
          <div class="activity-list">
            <div class="activity-item" v-for="(item, index) in activities" :key="index">
              <div class="activity-icon">
                <el-icon><component :is="item.icon" /></el-icon>
              </div>
              <div class="activity-content">
                <p class="activity-text">{{ item.text }}</p>
                <span class="activity-time">{{ item.time }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script lang="ts" setup>
import { User, Top, Bottom, View, ShoppingCart, Bell, Grid, Document, Plus, Upload, Setting, DataAnalysis } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

// 获取 auth store
const authStore = useAuthStore()

// 快捷操作
const quickActions = [
  { label: '添加用户', icon: Plus, color: '#67c23a', onClick: () => ElMessage.info('添加用户') },
  { label: '数据导出', icon: Upload, color: '#409eff', onClick: () => ElMessage.info('数据导出') },
  { label: '系统设置', icon: Setting, color: '#e6a23c', onClick: () => ElMessage.info('系统设置') },
  { label: '数据分析', icon: DataAnalysis, color: '#f56c6c', onClick: () => ElMessage.info('数据分析') },
]

// 最近动态
const activities = [
  { icon: User, text: '新用户 "张三" 注册', time: '5 分钟前' },
  { icon: ShoppingCart, text: '订单 #12345 已支付', time: '15 分钟前' },
  { icon: Document, text: '系统备份完成', time: '1 小时前' },
  { icon: Bell, text: '安全警告：异常登录尝试', time: '2 小时前' },
]
</script>

<style scoped lang="scss">
.dashboard-container {
  padding: 0;
}

/* 欢迎横幅 */
.welcome-banner {
  margin-bottom: 24px;
  
  .banner-content {
    padding: 24px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 12px;
    color: #fff;
    box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
    
    @media (max-width: 768px) {
      padding: 20px;
    }
  }
  
  .welcome-title {
    font-size: 24px;
    font-weight: 600;
    margin: 0 0 8px 0;
    
    @media (max-width: 768px) {
      font-size: 20px;
    }
  }
  
  .welcome-subtitle {
    font-size: 14px;
    opacity: 0.9;
    margin: 0;
  }
}

/* 统计卡片 */
.stat-cards {
  margin-bottom: 24px;
  
  .stat-card {
    border-radius: 12px;
    transition: all 0.3s;
    margin-bottom: 20px;
    
    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
    }
    
    .card-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 16px;
      
      .icon-wrapper {
        width: 48px;
        height: 48px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
      }
      
      .card-label {
        font-size: 14px;
        color: #909399;
        margin-left: 12px;
      }
    }
    
    .card-value {
      font-size: 32px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 8px;
    }
    
    .card-trend {
      display: flex;
      align-items: center;
      font-size: 13px;
      
      &.positive {
        color: #67c23a;
      }
      
      &.negative {
        color: #f56c6c;
      }
      
      .el-icon {
        margin-right: 4px;
      }
    }
  }
  
  .user-card .icon-wrapper { background: linear-gradient(135deg, #667eea, #764ba2); }
  .view-card .icon-wrapper { background: linear-gradient(135deg, #f093fb, #f5576c); }
  .order-card .icon-wrapper { background: linear-gradient(135deg, #4facfe, #00f2fe); }
  .message-card .icon-wrapper { background: linear-gradient(135deg, #43e97b, #38f9d7); }
}

/* 快捷操作和最近动态 */
.quick-actions {
  .action-card {
    border-radius: 12px;
    margin-bottom: 20px;
    
    .card-title {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      
      .el-icon {
        color: #007bff;
      }
    }
  }
  
  .action-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 16px;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s;
    margin-bottom: 8px;
    
    &:hover {
      background-color: #f5f7fa;
      transform: translateY(-2px);
    }
    
    .action-icon {
      width: 48px;
      height: 48px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      margin-bottom: 8px;
    }
    
    .action-label {
      font-size: 13px;
      color: #606266;
    }
  }
  
  .activity-list {
    .activity-item {
      display: flex;
      align-items: flex-start;
      padding: 12px 0;
      border-bottom: 1px solid #f0f0f0;
      
      &:last-child {
        border-bottom: none;
      }
      
      .activity-icon {
        width: 36px;
        height: 36px;
        border-radius: 8px;
        background-color: #f5f7fa;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #007bff;
        margin-right: 12px;
        flex-shrink: 0;
      }
      
      .activity-content {
        flex: 1;
        min-width: 0;
        
        .activity-text {
          font-size: 14px;
          color: #303133;
          margin: 0 0 4px 0;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }
        
        .activity-time {
          font-size: 12px;
          color: #909399;
        }
      }
    }
  }
}
</style>

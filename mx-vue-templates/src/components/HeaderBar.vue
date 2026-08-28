<template>
  <el-header class="header-bar">
    <div class="sidebar-toggle" @click="toggleSidebar">
      <el-icon>
        <component :is="props.collapsed ? Expand : Fold"/>
      </el-icon>
    </div>


    <div class="header-right">
      <el-dropdown trigger="click" class="dropdown-avatar">
        <span class="el-dropdown-link">
          <el-avatar size="default" :src="userInfo.photoUri"/>
          <span class="username">{{ userInfo.realName }}</span>
          <el-icon class="arrow-icon"><ArrowDown/></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu class="dropdown-menu">
            <el-dropdown-item @click="goProfile">个人信息</el-dropdown-item>
            <el-dropdown-item @click="goUpdatePassword">修改密码</el-dropdown-item>
            <el-dropdown-item divided @click="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </el-header>
</template>

<script lang="ts" setup>
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, Fold, Expand } from '@element-plus/icons-vue'
import avatarImg from '@/assets/images/no_image.gif'
import { computed } from "vue"
import { useAuthStore } from '@/stores/auth'
import { useTokenStore } from '@/stores/token'
import { post } from '@/util/request'
import { SecurityApi } from '@/api/security/security'

const props = defineProps<{ toggleSidebar: () => void, collapsed: boolean }>()
const toggleSidebar = props.toggleSidebar

// 获取 store 实例
const authStore = useAuthStore()
const tokenStore = useTokenStore()

const userInfo = computed(() => ({
  realName: authStore.user?.realName ?? '管理员',
  photoUri: authStore.user?.photoUri ?? avatarImg
}))

const router = useRouter()

//跳转修改个人信息
const goProfile = () => {
  router.push('/security/admin/info')
}
//跳转修改密码
const goUpdatePassword = () => {
  router.push('/security/admin/update_password')
}
//退出登录
const logout = () => {
  ElMessageBox.confirm(
      '是否确认退出登录？',
      '警告',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning',
        customClass: 'mx-confirm',
      }
  ).then(async () => {
    // 通知后端使会话失效；无论成功失败，前端都继续登出
    await post(SecurityApi.LOGOUT, {}, { failMsg: '退出失败' })
    ElMessage.success('退出成功')
    // 清除登录状态（多标签保留在 localStorage，重登后还在）
    tokenStore.clearToken()
    authStore.logout()
    setTimeout(() => {
      router.push("/security/login_view")
    }, 1000)
  }).catch(() => {
    // 取消操作
  })
}
</script>

<style lang="scss" scoped>
.header-bar {
  height: 60px;
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #fff;
  border-left: none;
}

.sidebar-toggle {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.3s;
  margin-right: 16px;

  &:hover {
    background-color: #f5f7fa;
  }

  .el-icon {
    font-size: 20px;
    color: #606266;
    transition: all 0.3s;
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.dropdown-avatar {
  .el-dropdown-link {
    display: flex;
    align-items: center;
    cursor: pointer;
    padding: 8px 12px;
    border-radius: 8px;
    transition: all 0.3s;

    &:hover {
      background-color: #f5f7fa;
    }
  }

  .username {
    margin-left: 12px;
    font-weight: 500;
    color: #303133;
    font-size: 14px;

    @media (max-width: 768px) {
      display: none;
    }
  }

  .arrow-icon {
    margin-left: 8px;
    font-size: 14px;
    color: #909399;
  }
}

.dropdown-menu {
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  border: 1px solid #ebeef5;

  .el-dropdown-menu__item {
    padding: 10px 20px;
    font-size: 14px;
    transition: all 0.3s;

    &:hover {
      background-color: #f5f7fa;
    }

    &.is-divided {
      border-top: 1px solid #ebeef5;
    }
  }
}
</style>

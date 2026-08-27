<template>
  <el-container class="admin-layout">
    <!-- 左侧菜单 -->
    <SidebarMenu :collapsed="isCollapse" :is-mobile="isMobile"  @update:collapsed="isCollapse = $event"/>

    <!-- 遮罩层 -->
    <transition name="fade">
      <div
          v-if="isMobile && !isCollapse"
          class="sidebar-mask"
          @click="isCollapse = true"
      ></div>
    </transition>

    <!-- 右侧内容 -->
    <el-container class="main-container">
      <el-header class="header-container">
        <HeaderBar
            :toggle-sidebar="toggleSidebar"
            :collapsed="isCollapse"
            :is-mobile="isMobile"
        />
      </el-header>

      <!-- 顶部多标签页 -->
      <TagsView />

      <el-main class="main-wrapper">
        <!-- :key 变化时重新挂载当前页，用于标签「刷新」 -->
        <router-view :key="refreshKey" />
      </el-main>

      <el-footer class="footer">
        © 2025 MyCompany Inc. All rights reserved.
      </el-footer>
    </el-container>
  </el-container>
</template>

<script lang="ts" setup>
import { ref, watch, provide, onMounted, onBeforeUnmount } from 'vue'
import { useRoute } from 'vue-router'
import SidebarMenu from '@/components/Sidebar.vue'
import HeaderBar from '@/components/HeaderBar.vue'
import TagsView from '@/components/TagsView.vue'
import { useTagsStore } from '@/stores/tags'

const isCollapse = ref(false)
const isMobile = ref(false)

const checkIsMobile = () => {
  isMobile.value = window.innerWidth <= 768
  if (isMobile.value) isCollapse.value = true
}

const toggleSidebar = () => {
  isCollapse.value = !isCollapse.value
}

// ========== 页面刷新（标签页「刷新」用）：key 变化重新挂载当前页 ==========
const refreshKey = ref(0)
const reload = () => {
  refreshKey.value++
}
provide('reload', reload)

// ========== 顶部多标签页 ==========
const route = useRoute()
const tagsStore = useTagsStore()

// 路由变化时把新页面加入标签
watch(
    () => route.path,
    () => {
      const title = route.meta?.title as string | undefined
      if (title) {
        tagsStore.addView({ path: route.path, title })
      }
    }
)

onMounted(() => {
  checkIsMobile()
  window.addEventListener('resize', checkIsMobile)

  // 初始化固定标签（首页）+ 把当前页加进来
  tagsStore.initAffixViews([{ path: '/admin/home', title: '首页' }])
  const title = route.meta?.title as string | undefined
  if (title) {
    tagsStore.addView({ path: route.path, title })
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', checkIsMobile)
})
</script>

<style lang="scss" scoped>
.admin-layout {
  height: 100vh;
  overflow: hidden;

  .main-container {
    flex-direction: column;
    height: 100vh;
    overflow: hidden;

    .header-container {
      height: 60px;
      padding: 0;
      flex-shrink: 0;
      box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
      z-index: 100;
    }

    .main-wrapper {
      flex: 1;
      background-color: #f5f7fa;
      padding: 20px;
      overflow-y: auto;
      overflow-x: hidden;
      
      @media (max-width: 768px) {
        padding: 12px;
      }
    }

    .footer {
      height: 40px;
      text-align: center;
      font-size: 12px;
      color: #909399;
      line-height: 40px;
      background-color: #fff;
      border-top: 1px solid #ebeef5;
      flex-shrink: 0;
    }
  }
}

/* 遮罩层动画 */
.sidebar-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 1000;
  backdrop-filter: blur(2px);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>

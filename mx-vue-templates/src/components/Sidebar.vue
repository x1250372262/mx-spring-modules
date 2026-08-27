<template>
  <!-- 遮罩层：手机端展开时显示 -->
  <transition name="fade">
    <div
        v-if="isMobile && !collapsed"
        class="sidebar-mask"
        @click="collapseSidebar"
    ></div>
  </transition>

  <!-- 侧边栏 -->
  <div
      :class="['sidebar', { collapsed, open: !collapsed && isMobile }]"
  >
    <!-- Logo -->
    <div class="sidebar-logo">
      <span class="logo-text full" :class="{ hidden: collapsed }">
        梦祥后台管理系统
      </span>
      <span class="logo-text short" :class="{ hidden: !collapsed }">
        梦祥
      </span>
    </div>

    <!-- 菜单容器（支持滚动） -->
    <div class="menu-wrapper">
      <!-- 菜单 -->
    <el-menu
        :default-active="defaultActive"
        :collapse="collapsed"
        :collapse-transition="false"
        background-color="transparent"
        text-color="#303133"
        active-text-color="#007bff"
        router
        unique-opened
        class="el-menu-vertical-demo"
    >
      <!-- 遍历缓存中的菜单数据 -->
      <template v-for="menu in menuList" :key="menu.id">
        <!-- 无子菜单的直接显示 -->
        <el-menu-item
          v-if="!menu.children || menu.children.length === 0"
          :index="getMenuIndex(menu)"
        >
          <el-icon><component :is="getIconComponent(menu.icon)" /></el-icon>
          <template #title>{{ menu.name }}</template>
        </el-menu-item>

        <!-- 有子菜单的显示为折叠面板 -->
        <el-sub-menu v-else :index="'menu-' + menu.id">
          <template #title>
            <el-icon><component :is="getIconComponent(menu.icon)" /></el-icon>
            <span>{{ menu.name }}</span>
          </template>
          <!-- 遍历二级菜单 -->
          <el-menu-item
            v-for="child in menu.children"
            :key="child.id"
            :index="getMenuIndex(child)"
          >
            {{ child.name }}
          </el-menu-item>
        </el-sub-menu>
      </template>
    </el-menu>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { Menu as MenuIcon } from '@element-plus/icons-vue'
import * as ElementPlusIcons from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { buildMenuTree, getMenuIndex } from '@/util/menu'

// 接收 props
const props = defineProps<{ collapsed: boolean; isMobile: boolean }>()
const emit = defineEmits<{
  (e: 'update:collapsed', value: boolean): void
}>()

// 获取 auth store - 从缓存读取菜单，扁平列表组装成树
const authStore = useAuthStore()
const menuList = computed(() => buildMenuTree(authStore.menuList || []))

const route = useRoute()
// 优先用路由 meta.activeMenu（子页面指定归属的菜单项），否则用当前路径
const defaultActive = computed(() => (route.meta?.activeMenu as string) || route.path)

/**
 * 老数据兼容：老项目的菜单 icon 存的是 mdi 类名（如 "mdi mdi-file-outline"），
 * Vue3 侧菜单管理里改存 Element Plus 图标名（如 "House"）。
 * 兼容逻辑：iconName 能按名字取到 EP 图标组件 → 正常显示；取不到（老 mdi 数据 / 没配 icon）→ 回退默认图标。
 * 后续老数据全部迁成 EP 图标名后，删掉回退分支，直接 return (ElementPlusIcons as any)[iconName] 即可。
 */
const getIconComponent = (iconName?: string) => {
  if (iconName && (ElementPlusIcons as any)[iconName]) {
    return (ElementPlusIcons as any)[iconName]
  }
  return MenuIcon
}

// 点击遮罩折叠侧边栏
const collapseSidebar = () => {
  emit('update:collapsed', true)
}
</script>

<style lang="scss" scoped>
/* 遮罩层淡入淡出 */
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

/* 侧边栏 */
.sidebar {
  position: relative;
  z-index: 1001;
  width: 240px;
  height: 100%;
  background: linear-gradient(to bottom, #ffffff, #fafafa);
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.04);
  display: flex;
  flex-direction: column;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;

  &.collapsed {
    width: 64px;
  }
}

/* 菜单容器 - 支持滚动 */
.menu-wrapper {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding-bottom: 20px;

  /* 自定义滚动条样式 */
  &::-webkit-scrollbar {
    width: 6px;
  }

  &::-webkit-scrollbar-thumb {
    background-color: rgba(0, 0, 0, 0.1);
    border-radius: 3px;

    &:hover {
      background-color: rgba(0, 0, 0, 0.2);
    }
  }

  &::-webkit-scrollbar-track {
    background-color: transparent;
  }
}

/* logo 区域 */
.sidebar-logo {
  position: relative;
  width: 100%;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 1px solid #f0f0f0;
  overflow: hidden;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  background-color: #fff;

  .logo-text {
    position: absolute;
    transition: opacity 0.3s ease, transform 0.3s ease;
    white-space: nowrap;

    &.hidden {
      opacity: 0;
      pointer-events: none;
      transform: translateX(-10px);
    }
  }
}

/* el-menu 样式优化 */
:deep(.el-menu-vertical-demo) {
  border-right: none;
  background-color: transparent;

  .el-menu-item, .el-sub-menu__title {
    height: 56px;
    line-height: 56px;
    margin: 4px 8px;
    border-radius: 8px;
    transition: all 0.3s;
    font-weight: 500;

    &:hover {
      background-color: #f5f7fa;
    }

    &.is-active {
      background-color: #e6f7ff;
      color: #007bff;

      .el-icon {
        color: #007bff;
      }
    }
  }

  .el-menu-item {
    padding-left: 20px !important;

    .el-icon {
      width: 20px;
      margin-right: 12px;
      font-size: 18px;
      transition: all 0.3s;
    }
  }

  .el-sub-menu {
    .el-sub-menu__title {
      padding-left: 20px !important;

      .el-icon {
        width: 20px;
        margin-right: 12px;
        font-size: 18px;
      }
    }

    .el-menu--inline {
      .el-menu-item {
        height: 48px;
        line-height: 48px;
        padding-left: 52px !important;
        font-size: 14px;
      }
    }
  }
}

/* 移动端适配 */
@media (max-width: 768px) {
  .sidebar {
    position: fixed;
    top: 0;
    left: 0;
    transform: translateX(-100%);
    transition: transform 0.5s cubic-bezier(0.4, 0, 0.2, 1),
                opacity 0.5s ease;
    box-shadow: 0 0 20px rgba(0, 0, 0, 0.15);

    &.open {
      transform: translateX(0);
      opacity: 1;
    }
  }
}
</style>

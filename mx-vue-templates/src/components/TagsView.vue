<template>
  <div class="tags-view" @click="closeContextMenu">
    <!-- 标签横向滚动区 -->
    <div ref="scrollRef" class="tags-scroll">
      <span
          v-for="tag in tagsStore.visitedViews"
          :key="tag.path"
          :data-path="tag.path"
          :class="['tags-item', { active: isActive(tag.path), affix: isAffix(tag.path) }]"
          @click="goTo(tag)"
          @contextmenu.prevent="openContextMenu(tag, $event)"
      >
        {{ tag.title }}
        <el-icon
            v-if="!isAffix(tag.path)"
            class="tags-item-close"
            @click.stop="closeTag(tag)"
        >
          <Close />
        </el-icon>
      </span>
    </div>

    <!-- 右侧：关闭其他 / 关闭所有 -->
    <el-dropdown
        trigger="click"
        class="tags-more"
        @command="handleCommand"
        @click.stop
    >
      <span class="more-btn">
        <el-icon><ArrowDown /></el-icon>
      </span>
      <template #dropdown>
        <el-dropdown-menu>
          <el-dropdown-item command="others">关闭其他</el-dropdown-item>
          <el-dropdown-item command="all">关闭所有</el-dropdown-item>
        </el-dropdown-menu>
      </template>
    </el-dropdown>

    <!-- 右键菜单 -->
    <ul
        v-if="contextMenu.visible"
        :style="{ left: contextMenu.left + 'px', top: contextMenu.top + 'px' }"
        class="context-menu"
        @click.stop
    >
      <li @click="handleContext('refresh')">刷新</li>
      <li @click="handleContext('current')">关闭当前</li>
      <li @click="handleContext('others')">关闭其他</li>
      <li @click="handleContext('all')">关闭所有</li>
    </ul>
  </div>
</template>

<script lang="ts" setup>
import { ref, reactive, watch, nextTick, inject } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowDown, Close } from '@element-plus/icons-vue'
import { useTagsStore, affixPaths } from '@/stores/tags'

const route = useRoute()
const router = useRouter()
const tagsStore = useTagsStore()

// 刷新：AdminLayout provide 的 reload，重新挂载当前页；没提供则整页刷新兜底
const reload = inject<(() => void) | undefined>('reload')

const isAffix = (path: string) => affixPaths.includes(path)
const isActive = (path: string) => route.path === path

/** 点击标签跳转 */
const goTo = (tag: any) => {
  if (route.path !== tag.path) {
    router.push(tag.path)
  }
}

/** 关闭标签：如果是当前页，跳到最后一个 */
const closeTag = (tag: any) => {
  const wasActive = route.path === tag.path
  tagsStore.delView(tag.path)
  if (wasActive) {
    const last = tagsStore.visitedViews[tagsStore.visitedViews.length - 1]
    router.push(last ? last.path : '/admin/home')
  }
}

/** 关闭其他标签（保留当前 + 固定标签） */
const closeOthers = (keepPath?: string) => {
  const path = keepPath || route.path
  tagsStore.delOthersViews(path)
  if (route.path !== path) {
    router.push(path)
  }
}

/** 关闭所有标签（保留固定标签），跳首页 */
const closeAll = () => {
  tagsStore.delAllViews()
  router.push('/admin/home')
}

/** 刷新当前页 */
const refreshTag = () => {
  if (reload) {
    reload()
  } else {
    router.go(0)
  }
}

// ========== 横向滚动：路由变化时把当前标签滚到可见位置 ==========
const scrollRef = ref<HTMLElement>()

watch(
    () => route.path,
    async () => {
      await nextTick()
      const el = scrollRef.value?.querySelector(`[data-path="${route.path}"]`)
      el?.scrollIntoView({ behavior: 'smooth', inline: 'nearest' })
    }
)

// ========== 右键菜单 ==========
const contextMenu = reactive({ visible: false, left: 0, top: 0, tag: null as any })

const openContextMenu = (tag: any, e: MouseEvent) => {
  contextMenu.tag = tag
  contextMenu.left = e.clientX
  contextMenu.top = e.clientY
  contextMenu.visible = true
}

const closeContextMenu = () => {
  contextMenu.visible = false
}

const handleContext = (action: string) => {
  const tag = contextMenu.tag
  contextMenu.visible = false
  if (!tag) return
  if (action === 'refresh') {
    refreshTag()
  } else if (action === 'current') {
    closeTag(tag)
  } else if (action === 'others') {
    closeOthers(tag.path)
  } else {
    closeAll()
  }
}

/** 右侧下拉命令 */
const handleCommand = (cmd: string) => {
  if (cmd === 'others') {
    closeOthers()
  } else {
    closeAll()
  }
}
</script>

<style scoped lang="scss">
.tags-view {
  display: flex;
  align-items: center;
  height: 40px;
  padding: 0 8px;
  background-color: #fff;
  border-bottom: 1px solid #ebeef5;
  flex-shrink: 0;

  .tags-scroll {
    flex: 1;
    height: 40px;
    display: flex;
    align-items: center;
    overflow-x: auto;
    overflow-y: hidden;
    white-space: nowrap;
    // 隐藏滚动条
    scrollbar-width: none;

    &::-webkit-scrollbar {
      display: none;
    }

    .tags-item {
      display: inline-flex;
      align-items: center;
      height: 26px;
      padding: 0 8px;
      margin-right: 6px;
      font-size: 12px;
      color: #495060;
      background: #fff;
      border: 1px solid #d8dce5;
      border-radius: 3px;
      cursor: pointer;
      flex-shrink: 0;
      user-select: none;

      // 当前页：实心蓝色高亮
      &.active {
        color: #fff;
        background: #007bff;
        border-color: #007bff;
      }

      .tags-item-close {
        display: inline-flex;
        align-items: center;
        justify-content: center;
        width: 16px;
        height: 16px;
        margin-left: 4px;
        border-radius: 50%;
        font-size: 12px;

        &:hover {
          background: #c0c4cc;
          color: #fff;
        }
      }

      &.active .tags-item-close:hover {
        background: rgba(255, 255, 255, 0.35);
      }
    }
  }

  .tags-more {
    flex-shrink: 0;
    margin-left: 8px;

    .more-btn {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      width: 24px;
      height: 24px;
      border-radius: 4px;
      cursor: pointer;
      color: #606266;

      &:hover {
        background-color: #f5f7fa;
      }
    }
  }

  .context-menu {
    position: fixed;
    z-index: 3000;
    margin: 0;
    padding: 4px 0;
    list-style: none;
    min-width: 100px;
    background: #fff;
    border: 1px solid #ebeef5;
    border-radius: 4px;
    box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.12);

    li {
      padding: 8px 16px;
      font-size: 14px;
      color: #606266;
      cursor: pointer;

      &:hover {
        background-color: #f5f7fa;
        color: #007bff;
      }
    }
  }
}
</style>

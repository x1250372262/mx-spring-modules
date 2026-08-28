<template>
  <div class="menu-list-page" @click="closeContextMenu">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">菜单管理</h2>
    </div>

    <div class="menu-layout">
      <!-- 左侧菜单树 -->
      <div class="tree-panel" v-loading="treeLoading">
        <el-tree
            :data="treeData"
            :props="{ label: 'name', children: 'children' }"
            node-key="id"
            highlight-current
            :expand-on-click-node="false"
            :default-expand-all="true"
            @node-contextmenu="handleNodeContextMenu"
        >
          <template #default="{ data }">
            <span class="tree-node">
              <el-icon>
                <FolderOpened v-if="data.children && data.children.length" />
                <Document v-else />
              </el-icon>
              <span class="tree-node-label">{{ data.name }}</span>
            </span>
          </template>
        </el-tree>
      </div>

      <!-- 右侧编辑表单（添加/编辑时显示），v-if 保证每次重新挂载，避免验证状态残留 -->
      <div v-if="formVisible" class="form-panel">
        <div class="form-title">{{ isEdit ? '编辑-' + form.name : '添加' }}</div>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
          <el-form-item v-if="!isEdit" label="父级菜单">
            <el-input v-model="form.parentName" readonly />
          </el-form-item>
          <el-form-item label="菜单名称" prop="name">
            <el-input v-model="form.name" placeholder="请输入菜单名称" />
          </el-form-item>
          <el-form-item label="菜单类型" prop="type">
            <el-select v-model="form.type" placeholder="请选择菜单类型" style="width: 100%">
              <el-option label="默认" :value="0" />
              <el-option label="公开" :value="1" />
              <el-option label="拥有者" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item label="是否隐藏" prop="hideStatus">
            <el-select v-model="form.hideStatus" placeholder="请选择是否隐藏" style="width: 100%">
              <el-option label="否" :value="0" />
              <el-option label="是" :value="1" />
            </el-select>
          </el-form-item>
          <el-form-item label="图标">
            <el-popover placement="bottom-start" width="340" trigger="click">
              <template #reference>
                <el-input v-model="form.icon" placeholder="点击选择图标" readonly>
                  <template #prefix>
                    <el-icon v-if="form.icon">
                      <component :is="form.icon" />
                    </el-icon>
                  </template>
                  <template #suffix>
                    <el-icon><ArrowDown /></el-icon>
                  </template>
                </el-input>
              </template>
              <div class="icon-picker">
                <el-input
                    v-model="iconSearch"
                    placeholder="搜索图标"
                    size="small"
                    clearable
                    class="icon-search"
                />
                <div class="icon-grid">
                  <span
                      v-for="name in filteredIcons"
                      :key="name"
                      :class="['icon-item', { active: name === form.icon }]"
                      :title="name"
                      @click="selectIcon(name)"
                  >
                    <el-icon><component :is="name" /></el-icon>
                  </span>
                  <div v-if="filteredIcons.length === 0" class="icon-empty">无匹配图标</div>
                </div>
              </div>
            </el-popover>
          </el-form-item>
          <el-form-item label="path">
            <el-input v-model="form.path" placeholder="子页面定位左侧导航，默认根据url定位" />
          </el-form-item>
          <el-form-item label="排序" prop="sort">
            <el-input type="number" min="0" v-model="form.sort" placeholder="请输入排序" />
          </el-form-item>
          <el-form-item label="url">
            <el-input v-model="form.url" placeholder="页面跳转url路径" />
          </el-form-item>
          <el-form-item label="权限码">
            <el-input v-model="form.permission" placeholder="不填则默认不需要权限控制" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="submitting" @click="handleSave">保存</el-button>
            <el-button @click="closeForm">关闭</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>

    <!-- 右键菜单 -->
    <ul
        v-if="contextMenu.visible"
        :style="{ left: contextMenu.left + 'px', top: contextMenu.top + 'px' }"
        class="context-menu"
        @click.stop
    >
      <li @click="handleContext('create')">添加下一级</li>
      <li v-if="!isRootNode" @click="handleContext('edit')">编辑</li>
      <li v-if="!isRootNode" @click="handleContext('delete')">删除</li>
    </ul>
  </div>
</template>

<script lang="ts" setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { FolderOpened, Document, ArrowDown } from '@element-plus/icons-vue'
import * as ElementPlusIcons from '@element-plus/icons-vue'
import { get, post } from '@/util/request'
import { MenuApi } from '@/api/security/menu'

// ========== 菜单树 ==========
const treeData = ref<any[]>([])
/** 左侧菜单树加载中 */
const treeLoading = ref(false)

/**
 * 老数据兼容：后端菜单接口返回的是老 jQuery 前端的 jstree 格式，
 * 名称字段是 text、id 藏在 a_attr.data_id，和 el-tree 要的 { id, name, children } 不一致。
 * 这里做一层映射：
 *   - 老数据 id 在 node.a_attr.data_id → 取它当 el-tree 的 node-key(id)
 *   - 老数据名称是 node.text → 当 el-tree 的 label(name)
 *   - children 递归映射
 * 后续后端接口统一成 { id, name, parentId, children } 后，删掉这个映射，
 * 直接给 el-tree 传后端字段即可。
 */
const mapMenuNode = (node: any): any => ({
  id: node.a_attr?.data_id,
  name: node.text,
  children: (node.children || []).map(mapMenuNode)
})

const loadTree = async () => {
  treeLoading.value = true
  try {
    const res = await get(MenuApi.LIST, { page: 1, pageSize: -1 }, { failMsg: '加载菜单失败' })
    if (res.isSuccess()) {
      // 兼容两种返回：数组直接是菜单；{ resultData: [...] } 取 resultData
      const data = res.data || []
      const list = Array.isArray(data) ? data : (data.resultData || [])
      const tree = list.map(mapMenuNode)
      treeData.value = [
        { id: '0', name: '菜单管理', children: tree }
      ]
    }
  } finally {
    treeLoading.value = false
  }
}

// ========== 编辑表单 ==========
const formRef = ref()
const formVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)

const form = reactive({
  id: '',
  parentId: '',
  parentName: '',
  name: '',
  type: '',
  hideStatus: '',
  icon: '',
  path: '',
  sort: 0,
  url: '',
  permission: '',
})

const rules = {
  name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择菜单类型', trigger: 'change' }],
  hideStatus: [{ required: true, message: '请选择是否隐藏', trigger: 'change' }],
  sort: [{ required: true, message: '请输入排序', trigger: 'change' }],
}

// ========== 图标选择（Element Plus 图标库） ==========
const allIcons = Object.keys(ElementPlusIcons)
const iconSearch = ref('')
const filteredIcons = computed(() => {
  const kw = iconSearch.value.trim().toLowerCase()
  if (!kw) {
    return allIcons
  }
  return allIcons.filter((name) => name.toLowerCase().includes(kw))
})
const selectIcon = (name: string) => {
  form.icon = name
}

const resetForm = () => {
  form.id = ''
  form.parentId = ''
  form.parentName = ''
  form.name = ''
  form.type = ''
  form.hideStatus = ''
  form.icon = ''
  form.path = ''
  form.sort = 0
  form.url = ''
  form.permission = ''
}

const closeForm = () => {
  formVisible.value = false
}

// ========== 右键菜单 ==========
const contextMenu = reactive({ visible: false, left: 0, top: 0, node: null as any })

const handleNodeContextMenu = (event: MouseEvent, data: any) => {
  contextMenu.node = data
  contextMenu.left = event.clientX
  contextMenu.top = event.clientY
  contextMenu.visible = true
}

// 根节点「菜单管理」：右键只保留「添加下一级」
const isRootNode = computed(() => contextMenu.node?.id === '0')

const closeContextMenu = () => {
  contextMenu.visible = false
}

const handleContext = async (action: string) => {
  const node = contextMenu.node
  contextMenu.visible = false
  if (!node) return
  if (action === 'create') {
    openCreate(node)
  } else if (action === 'edit') {
    openEdit(node)
  } else if (action === 'delete') {
    handleDelete(node)
  }
}

// 添加下一级
const openCreate = (node: any) => {
  resetForm()
  form.parentId = node.id
  form.parentName = node.name
  isEdit.value = false
  formVisible.value = true
}

// 编辑：拉详情回填（不显示父级）
const openEdit = async (node: any) => {
  if (!node.id || node.id === '0') return
  const res = await get(MenuApi.DETAIL, { id: node.id }, { failMsg: '加载菜单失败' })
  if (res.isSuccess()) {
    Object.assign(form, res.data)
    form.parentName = ''
    isEdit.value = true
    formVisible.value = true
  }
}

// 删除
const handleDelete = (node: any) => {
  if (!node.id || node.id === '0') return
  ElMessageBox.confirm('是否确定删除该菜单？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
    customClass: 'mx-confirm',
    closeOnClickModal: false,
  }).then(async () => {
    const res = await post(MenuApi.DELETE, { id: node.id }, { failMsg: '删除失败' })
    if (res.isSuccess()) {
      ElMessage.success('删除成功')
      loadTree()
    }
  }).catch(() => {})
}

// 保存：新增/编辑
const handleSave = async () => {
  const valid = await formRef.value?.validate().then(() => true).catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const url = isEdit.value ? MenuApi.UPDATE : MenuApi.CREATE
    const res = await post(url, { ...form }, { failMsg: '保存失败' })
    if (res.isSuccess()) {
      ElMessage.success('操作成功')
      formVisible.value = false
      loadTree()
    }
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadTree()
})
</script>

<style scoped lang="scss">
.menu-layout {
  display: flex;
  gap: 16px;
  align-items: flex-start;

  .tree-panel {
    width: 320px;
    background: #fff;
    border-radius: 8px;
    padding: 16px;
    max-height: calc(100vh - 180px);
    overflow-y: auto;

    // 强制树节点文字为深色，避免白色看不见
    :deep(.el-tree) {
      color: #303133;
      --el-tree-text-color: #303133;

      .el-tree-node__content {
        color: #303133;
      }
    }

    .tree-node {
      display: inline-flex;
      align-items: center;
      gap: 4px;

      .el-icon {
        font-size: 16px;
        color: #909399;
      }
    }
  }

  .form-panel {
    flex: 1;
    min-width: 0;
    //max-width: 640px;   // 限制宽度，不挤左侧树
    background: #fff;
    border-radius: 8px;
    padding: 20px;

    .form-title {
      font-size: 16px;
      font-weight: 600;
      margin-bottom: 16px;
    }
  }
}

// 手机端：左侧树在上、右侧表单在下，竖排
@media (max-width: 768px) {
  .menu-layout {
    flex-direction: column;
    align-items: stretch;

    .tree-panel {
      width: 100%;
      max-height: 40vh;
    }

    .form-panel {
      max-width: 100%;
    }
  }
}

// ========== 图标选择器 ==========
.icon-picker {
  .icon-search {
    margin-bottom: 8px;
  }

  .icon-grid {
    display: grid;
    grid-template-columns: repeat(8, 1fr);
    gap: 4px;
    max-height: 200px;
    overflow-y: auto;

    .icon-item {
      display: flex;
      align-items: center;
      justify-content: center;
      height: 32px;
      border: 1px solid #ebeef5;
      border-radius: 4px;
      cursor: pointer;
      font-size: 18px;
      color: #606266;

      &:hover {
        background: #f5f7fa;
        color: #007bff;
      }

      &.active {
        background: #e6f7ff;
        border-color: #007bff;
        color: #007bff;
      }
    }
  }

  .icon-empty {
    text-align: center;
    color: #c0c4cc;
    padding: 16px 0;
  }
}

.context-menu {
  position: fixed;
  z-index: 3000;
  margin: 0;
  padding: 4px 0;
  list-style: none;
  min-width: 110px;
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
</style>

<template>
  <div>
    <el-upload
        ref="uploadEl"
        class="upload-box"
        :action="uploadUrl"
        :headers="headers"
        v-model:file-list="fileList"
        :limit="limit"
        :list-type="mode=='multiple'?'picture-card':'picture'"
        :multiple="isMultiple"
        :show-file-list="isMultiple"
        :before-upload="beforeUpload"
        :on-success="handleSuccess"
        :on-error="handleError"
        :on-remove="handleRemove"
        :on-preview="handlePreview"
        :on-exceed="handleExceed"
    >
      <!-- 单图模式显示圆形图片或加号 -->
      <template #default>
        <div
            v-if="!isMultiple"
            class="single-placeholder"
            :style="singleStyle">
          <el-icon v-if="fileList.length === 0">
            <Plus/>
          </el-icon>
        </div>

        <!-- 多图模式加号 -->
        <div
            v-else-if="isMultiple && fileList.length < limit"
            class="upload-placeholder">
          <el-icon>
            <Plus/>
          </el-icon>
        </div>
      </template>

    </el-upload>

    <!-- 单图和多图都可预览（append-to-body 避免被外层弹窗裁剪、层级不对） -->
    <el-dialog v-model="dialogVisible" width="50%" append-to-body>
      <img :src="dialogImageUrl" style="width:100%"/>
    </el-dialog>
  </div>
</template>

<script lang="ts" setup>import {ref, computed, watch} from 'vue'
import {ElMessage, genFileId, UploadRawFile} from 'element-plus'
import {Plus} from '@element-plus/icons-vue'
import {BaseApi} from '@/api/base'
import type {UploadProps, UploadUserFile} from 'element-plus'
// 引入配置文件
import config from '@/config'

interface Props {
  /** 单图模式为字符串，多图模式为字符串数组 */
  modelValue?: string | string[]
  mode?: 'single' | 'multiple'  //增加一个 单图 多图 头像  头像就是圆形的
  limit?: number
  maxSize?: number // b
  accept?: string[]
  shape?: 'circle' | 'square'
  width?: string
  height?: string
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: '',
  mode: 'single',
  limit: 1,
  maxSize: 10,
  accept: () => ['image/png', 'image/jpeg'],
  shape: 'circle',
  width: '100px',
  height: '100px',
})

type EmitType = {
  (e: 'update:modelValue', value: string | string[]): void
  (e: 'success', url: string): void
  (e: 'remove', url: string): void
}

const emit = defineEmits<EmitType>()

const uploadUrl = config.baseURL + BaseApi.UPLOAD_FILE
const headers = {'x-requested-with': 'XMLHttpRequest'}

const uploadEl = ref<any>(null)
const fileList = ref<UploadUserFile[]>([])
const uploading = ref(false) // 添加上传状态

const dialogVisible = ref(false)
const dialogImageUrl = ref('')

const isMultiple = computed(() => props.mode === 'multiple')

// 单图样式：circle 圆形 / square 方形
const singleStyle = computed(() => ({
  width: props.width,
  height: props.height,
  borderRadius: props.shape === 'square' ? '0' : '50%',
  cursor: 'pointer',
  backgroundImage: fileList.value[0]?.url ? `url(${fileList.value[0].url})` : '',
  backgroundSize: 'cover',
  backgroundPosition: 'center',
  display: 'flex',
  alignItems: 'center',
  justifyContent: 'center',
  fontSize: '28px',
  color: '#8c939d',
  border: '1px dashed #d9d9d9',
}))



// 超出限制处理
const handleExceed: UploadProps['onExceed'] = (files) => {
  uploadEl.value!.clearFiles()
  const file = files[0] as UploadRawFile
  file.uid = genFileId()
  uploading.value = true
  uploadEl.value!.handleStart(file)
  uploadEl.value!.submit()
}
// 上传前校验 - 修改为始终返回 true，并在内部处理错误
const beforeUpload: UploadProps['beforeUpload'] = (file) => {
  console.log("beforeUpload")
  const isAllowed = props.accept!.includes(file.type)
  const isLtMax = file.size / 1024 / 1024 <= props.maxSize!

  if (!isAllowed) {
    ElMessage.error(`只能上传 ${props.accept!.join(', ')} 类型文件`)
    return false
  }
  if (!isLtMax) {
    ElMessage.error(`文件大小不能超过 ${props.maxSize}MB!`)
    return false
  }


  return true
}

// 上传成功
const handleSuccess: UploadProps['onSuccess'] = (res: any, uploadFile: any, uploadFiles: any) => {
  uploading.value = false
  if (res.code === '00000' && res.data) {
    const url = res.data.url
    const newFile: UploadUserFile = {name: uploadFile.name, url}

    if (!isMultiple.value) {
      fileList.value = [newFile]
    } else {
      fileList.value.push(newFile)
    }

    emitModel()
    emit('success', url)
    ElMessage.success('上传成功')
  } else {
    // 上传失败时，使用 Element Plus 提供的方法更新文件状态
    // uploadEl.value?.setFileStatus(uploadFile.uid, 'error')
    ElMessage.error(res.msg || '上传失败')
  }
}


// 上传失败 - 保留文件在列表中
const handleError = (error: Error, uploadFile: UploadUserFile) => {
  console.log(1111)
  uploading.value = false
  // 使用 Element Plus 提供的方法更新文件状态
  // uploadEl.value?.setFileStatus(uploadFile.uid, 'error')
  ElMessage.error('上传失败，请稍后重试')
}


// 删除
const handleRemove: UploadProps['onRemove'] = (file) => {
  fileList.value = fileList.value.filter(f => f.url !== file.url)
  emitModel()
  if (file.url) emit('remove', file.url)
}

// 预览
const handlePreview: UploadProps['onPreview'] = (file) => {
  dialogImageUrl.value = file.url || ''
  dialogVisible.value = true
}


// 按模式对外发值：单图发字符串，多图发数组
const emitModel = () => {
  const urls = fileList.value.map(f => f.url!).filter(Boolean)
  emit('update:modelValue', isMultiple.value ? urls : (urls[0] || ''))
}

// 归一化外部值：单图字符串 / 多图数组 → 统一成数组
const toUrlArray = (val: string | string[] | undefined): string[] => {
  if (isMultiple.value) {
    return Array.isArray(val) ? val.filter(Boolean) : []
  }
  return typeof val === 'string' && val ? [val] : []
}

// 同步外部 v-model
watch(
    () => props.modelValue,
    (newVal) => {
      const urls = toUrlArray(newVal)
      // 只在 fileList 为空时初始化（第一次加载或父组件重置）
      if (urls.length === 0) {
        fileList.value = []
      } else if (fileList.value.length === 0) {
        fileList.value = urls.map(url => ({
          name: url.split('/').pop() || '',
          url,
          status: 'success', // 告诉 Element Plus 这是已经上传成功的文件
        }))
      }
    },
    {immediate: true}
)

import {nextTick} from 'vue'
</script>

<style scoped lang="scss">.upload-box {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.single-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
}

.upload-placeholder {
  width: 100px;
  height: 100px;
  border: 1px dashed #d9d9d9;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

/* 添加错误状态的样式 */
:deep(.el-upload-list__item.is-error) {
  border: 1px solid #f56c6c;
}
</style>

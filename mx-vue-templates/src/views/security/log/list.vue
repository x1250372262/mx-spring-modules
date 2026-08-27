<template>
  <div class="list-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">操作日志</h2>
    </div>

    <mx-table
        ref="tableRef"
        :columns="columns"
        :list-url="LogApi.LOG_LIST"
        :delete-url="LogApi.LOG_DELETE"
        :show-update="false"
        :show-create="false"
        :show-detail="true"
        column-storage-key="mx_columns_log_list"
        @detail="openDetail"
    >
      <!-- 搜索区 -->
      <template #search="{ form }">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="请输入标题" clearable style="width: 200px;" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker
              v-model="form.startTime"
              type="datetime"
              placeholder="请选择开始时间"
              value-format="x"
              clearable
              style="width: 200px;"
          />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker
              v-model="form.endTime"
              type="datetime"
              placeholder="请选择结束时间"
              value-format="x"
              clearable
              style="width: 200px;"
          />
        </el-form-item>
      </template>

      <!-- 内容列：截断显示，点击查看完整 -->
      <template #requestUrl="{ row }">
        <span class="more-text" :title="row.requestUrl" @click="TextUtils.showMore(row.requestUrl,'信息')">
          {{ TextUtils.truncate(row.requestUrl) }}
        </span>
      </template>
    </mx-table>

    <!-- ========== 日志详情弹窗（只读，无保存） ========== -->
    <el-dialog
        v-model="dialogVisible"
        :title="title"
        :width="width"
        :close-on-click-modal="false"
        class="mx-dialog"
        destroy-on-close
    >
      <el-form :model="data" label-width="120px">
        <el-form-item label="标题">
          <el-input v-model="data.title" :readonly="readonly" />
        </el-form-item>
        <el-form-item label="类型名称">
          <el-input v-model="data.typeName" :readonly="readonly" />
        </el-form-item>
        <el-form-item label="操作人名称">
          <el-input v-model="data.userName" :readonly="readonly" />
        </el-form-item>
        <el-form-item label="创建时间">
          <el-input v-model="data.createTime" :readonly="readonly" />
        </el-form-item>
        <el-form-item label="请求路径">
          <el-input v-model="data.requestUrl" :readonly="readonly" />
        </el-form-item>
        <el-form-item label="请求参数">
          <el-input v-model="data.requestParam" :readonly="readonly" />
        </el-form-item>
        <el-form-item label="返回错误码">
          <el-input v-model="data.returnCode" :readonly="readonly" />
        </el-form-item>
        <el-form-item label="返回错误信息">
          <el-input v-model="data.returnMessage" :readonly="readonly" />
        </el-form-item>
        <el-form-item label="返回结果">
          <el-input v-model="data.returnResult" :readonly="readonly" />
        </el-form-item>
        <el-form-item label="类名称">
          <el-input v-model="data.className" :readonly="readonly" />
        </el-form-item>
        <el-form-item label="方法名">
          <el-input v-model="data.methodName" :readonly="readonly" />
        </el-form-item>
        <el-form-item label="IP地址">
          <el-input v-model="data.ip" :readonly="readonly" />
        </el-form-item>
        <el-form-item label="位置">
          <el-input v-model="data.location" :readonly="readonly" />
        </el-form-item>
        <el-form-item label="操作系统">
          <el-input v-model="data.os" :readonly="readonly" />
        </el-form-item>
        <el-form-item label="浏览器">
          <el-input v-model="data.browser" :readonly="readonly" />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script lang="ts" setup>
import { ref } from 'vue'
import MxTable from '@/components/MxTable.vue'
import { LogApi } from '@/api/security/log'
import { TextUtils, DateUtils } from '@/util/tool'
import { useMxCrud } from '@/composables/useMxCrud'

// ========== 表格列配置 ==========
const columns = [
  { field: 'title', title: '标题', align: 'center' },
  {
    field: 'returnCode', title: '状态', align: 'center',
    formatter: (value: any) => value === '00000'
        ? "<span style='color:green'>成功</span>"
        : "<span style='color:red'>失败</span>"
  },
  { field: 'typeName', title: '类型', align: 'center' },
  { field: 'userName', title: '操作人', align: 'center' },
  { field: 'requestUrl', title: '请求路径', align: 'center' },
  { field: 'ip', title: 'ip地址', align: 'center' },
  { field: 'location', title: '位置', align: 'center' },
  { field: 'createTime', title: '创建时间', align: 'center', formatter: (value: any) => DateUtils.formatDate(value) },
]

const tableRef = ref<InstanceType<typeof MxTable>>()

// ========== 详情弹窗 ==========
// 日志只有详情，不配 create/update 接口；createTime 声明 datetime 类型，
// 回填时自动把时间戳转成显示字符串，不用再手写 beforeSubmit 转换了
const { data, dialogVisible, readonly, title, width, openDetail} = useMxCrud({
  title: '日志',
  detailUrl: LogApi.LOG_DETAIL,
  types: {
    createTime: 'datetime',
  },
})
</script>

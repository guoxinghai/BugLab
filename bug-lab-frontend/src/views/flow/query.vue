<template>
  <div class="flow-query-page">
    <h1 class="page-title">流程查询</h1>

    <div class="tab-bar">
      <el-radio-group v-model="activeTab" @change="loadData">
        <el-radio-button label="started">我发起的</el-radio-button>
        <el-radio-button label="handled">我经办的</el-radio-button>
      </el-radio-group>
    </div>

    <el-table :data="dataList" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="flowName" label="流程名称" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button size="small" @click="showDetail(row)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getMyStarted, getMyHandled } from '@/api/flow'

const activeTab = ref('started')
const dataList = ref<any[]>([])

const loadData = async () => {
  let res
  if (activeTab.value === 'started') {
    res = await getMyStarted({ pageNum: 1, pageSize: 100 })
  } else {
    res = await getMyHandled({ pageNum: 1, pageSize: 100 })
  }
  if ((res as any).code === 200) {
    dataList.value = (res as any).data.records
  }
}

const getStatusType = (status: string) => {
  const map: any = {
    'processing': 'warning',
    'approved': 'success',
    'rejected': 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status: string) => {
  const map: any = {
    'pending': '待处理',
    'processing': '处理中',
    'approved': '已通过',
    'rejected': '已驳回'
  }
  return map[status] || status
}

const showDetail = (row: any) => {
  ElMessage.info('查看详情功能开发中')
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.flow-query-page {
  background: white;
  padding: 24px;
  border-radius: 8px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
}

.tab-bar {
  margin-bottom: 20px;
}
</style>

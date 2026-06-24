<template>
  <div class="flow-todo-page">
    <h1 class="page-title">我的待办</h1>

    <el-table :data="todoList" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="flowName" label="流程名称" />
      <el-table-column label="发起人">
        <template #default="{ row }">
          {{ row.startUserName }}
        </template>
      </el-table-column>
      <el-table-column label="当前节点">
        <template #default="{ row }">
          <el-tag type="warning">{{ getNodeName(row.currentNodeId) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态">
        <template #default="{ row }">
          <el-tag>{{ getStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="showHandleDialog(row)">处理</el-button>
          <el-button size="small" @click="showDetail(row)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 处理对话框 -->
    <el-dialog v-model="handleDialog.visible" title="流程处理" width="600px">
      <div class="process-form">
        <p><strong>流程：</strong>{{ handleDialog.flowName }}</p>
        <p><strong>发起人：</strong>{{ handleDialog.startUserName }}</p>

        <el-form label-width="100px" style="margin-top: 16px">
          <el-form-item label="处理意见">
            <el-input v-model="handleDialog.comment" type="textarea" :rows="3" placeholder="请输入处理意见" />
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <el-button @click="handleDialog.visible = false">取消</el-button>
        <el-button type="success" @click="handleApprove">通过</el-button>
        <el-button type="danger" @click="handleReject">驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getTodoList, approveFlow, rejectFlow } from '@/api/flow'

const todoList = ref<any[]>([])

const handleDialog = reactive({
  visible: false,
  instanceId: null as number | null,
  flowName: '',
  startUserName: '',
  comment: ''
})

const loadTodoList = async () => {
  const res: any = await getTodoList({ pageNum: 1, pageSize: 100 })
  if (res.code === 200) {
    todoList.value = res.data.records
  }
}

const getNodeName = (nodeId: number) => {
  // 简化实现
  return '审核节点'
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

const showHandleDialog = (row: any) => {
  handleDialog.visible = true
  handleDialog.instanceId = row.id
  handleDialog.flowName = row.flowName
  handleDialog.startUserName = row.startUserName
  handleDialog.comment = ''
}

const showDetail = (row: any) => {
  // 查看详情
  ElMessage.info('查看详情功能开发中')
}

const handleApprove = async () => {
  const res: any = await approveFlow(handleDialog.instanceId!, handleDialog.comment)
  if (res.code === 200) {
    ElMessage.success('审批通过')
    handleDialog.visible = false
    loadTodoList()
  }
}

const handleReject = async () => {
  const res: any = await rejectFlow(handleDialog.instanceId!, handleDialog.comment)
  if (res.code === 200) {
    ElMessage.success('已驳回')
    handleDialog.visible = false
    loadTodoList()
  }
}

onMounted(() => {
  loadTodoList()
})
</script>

<style scoped>
.flow-todo-page {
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

.process-form p {
  margin-bottom: 8px;
  color: #606266;
}
</style>

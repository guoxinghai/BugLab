<template>
  <div class="flow-start-page">
    <h1 class="page-title">发起流程</h1>

    <!-- 流程列表 -->
    <div class="flow-cards">
      <div
        v-for="flow in flowList"
        :key="flow.id"
        class="flow-card"
        @click="showStartDialog(flow)"
      >
        <h3>{{ flow.flowName }}</h3>
        <el-tag type="success">已上线</el-tag>
      </div>
    </div>

    <!-- 发起流程对话框 -->
    <el-dialog v-model="startDialog.visible" :title="`发起流程 - ${startDialog.flowName}`" width="600px">
      <el-form :model="startDialog.formData" label-width="100px">
        <el-form-item v-for="field in startDialog.fields" :key="field.id" :label="field.fieldName">
          <el-input v-if="field.fieldType === 'text'" v-model="startDialog.formData[field.fieldName]" />
          <el-date-picker
            v-else-if="field.fieldType === 'date'"
            v-model="startDialog.formData[field.fieldName]"
            type="date"
            placeholder="选择日期"
          />
          <el-input v-else v-model="startDialog.formData[field.fieldName]" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="startDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="handleStart">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getPublishedFlows, getFlowNodes, startFlow } from '@/api/flow'

const flowList = ref<any[]>([])

const startDialog = reactive({
  visible: false,
  flowId: null as number | null,
  flowName: '',
  fields: [] as any[],
  formData: {} as any
})

const loadFlows = async () => {
  const res: any = await getPublishedFlows()
  if (res.code === 200) {
    flowList.value = res.data.records
  }
}

const showStartDialog = async (flow: any) => {
  startDialog.visible = true
  startDialog.flowId = flow.id
  startDialog.flowName = flow.flowName
  startDialog.formData = {}

  // 加载表单字段
  const res: any = await getFlowNodes(flow.id)
  if (res.code === 200) {
    startDialog.fields = res.data.fields || []
  }
}

const handleStart = async () => {
  const res: any = await startFlow({
    flowId: startDialog.flowId,
    formData: startDialog.formData
  })
  if (res.code === 200) {
    ElMessage.success('流程发起成功')
    startDialog.visible = false
  }
}

onMounted(() => {
  loadFlows()
})
</script>

<style scoped>
.flow-start-page {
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

.flow-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.flow-card {
  padding: 24px;
  border: 1px solid #e6e6e6;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.flow-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.flow-card h3 {
  margin-bottom: 8px;
  color: #303133;
}
</style>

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
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="getNodeTagType(row)" size="small">{{ getNodeDisplayName(row) }}</el-tag>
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

    <!-- 普通审批/驳回对话框 -->
    <el-dialog v-model="handleDialog.visible" title="流程处理" width="700px" destroy-on-close>
      <div v-loading="handleDialog.loading" class="process-form">
        <p><strong>流程：</strong>{{ handleDialog.flowName }}</p>
        <p><strong>发起人：</strong>{{ handleDialog.startUserName }}</p>

        <!-- 表单字段 -->
        <div v-if="handleDialog.fields.length > 0" style="margin-top: 16px">
          <div class="section-title">表单数据</div>
          <el-form label-width="100px">
            <el-form-item
              v-for="field in handleDialog.fields"
              :key="field.id"
              :label="field.fieldName + (field.required === 1 ? ' *' : '')"
            >
              <el-input
                v-if="field.fieldType === 'text'"
                v-model="handleDialog.formData[field.fieldName]"
                :disabled="!handleDialog.isStartNode"
                :placeholder="handleDialog.isStartNode ? '请输入' + field.fieldName : ''"
                :maxlength="field.maxLength && Number(field.maxLength) > 0 ? Number(field.maxLength) : undefined"
                :show-word-limit="handleDialog.isStartNode && field.maxLength && Number(field.maxLength) > 0"
              />
              <el-input
                v-else-if="field.fieldType === 'textarea'"
                v-model="handleDialog.formData[field.fieldName]"
                type="textarea"
                :rows="2"
                :disabled="!handleDialog.isStartNode"
                :placeholder="handleDialog.isStartNode ? '请输入' + field.fieldName : ''"
                :maxlength="field.maxLength && Number(field.maxLength) > 0 ? Number(field.maxLength) : undefined"
                :show-word-limit="handleDialog.isStartNode && field.maxLength && Number(field.maxLength) > 0"
              />
              <el-date-picker
                v-else-if="field.fieldType === 'date'"
                v-model="handleDialog.formData[field.fieldName]"
                type="date"
                :disabled="!handleDialog.isStartNode"
                :placeholder="handleDialog.isStartNode ? '请选择日期' : ''"
                value-format="YYYY-MM-DD"
              />
              <span v-else>{{ handleDialog.formData[field.fieldName] ?? '-' }}</span>
            </el-form-item>
          </el-form>
        </div>

        <el-form label-width="100px" style="margin-top: 16px">
          <el-form-item label="处理意见">
            <el-input
              v-model="handleDialog.comment"
              type="textarea"
              :rows="3"
              maxlength="100"
              show-word-limit
              placeholder="请输入处理意见（最多100字）"
            />
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <el-button @click="handleDialog.visible = false">取消</el-button>
        <el-button v-if="handleDialog.isStartNode" type="primary" @click="handleApprove">提交</el-button>
        <template v-else>
          <el-button type="success" @click="handleApprove">通过</el-button>
          <el-button type="danger" @click="handleReject">驳回</el-button>
        </template>
      </template>
    </el-dialog>

    <!-- 分发对话框 -->
    <el-dialog v-model="distDialog.visible" title="分发处理人" width="700px" :close-on-click-modal="false">
      <div v-loading="distDialog.loading">
        <el-alert
          title="请分配审核员和复核员，分发后由被分配的用户处理后续审批和复核节点"
          type="info"
          show-icon
          :closable="false"
          style="margin-bottom: 16px"
        />

        <!-- 表单字段（只读展示） -->
        <div class="section-title">表单数据</div>
        <el-descriptions :column="2" border v-if="distDialog.fields.length > 0">
          <el-descriptions-item
            v-for="field in distDialog.fields"
            :key="field.id"
            :label="field.fieldName"
          >
            {{ distDialog.formData[field.fieldName] ?? '-' }}
          </el-descriptions-item>
        </el-descriptions>
        <el-empty v-else description="暂无表单字段" :image-size="50" />

        <el-row :gutter="24" style="margin-top: 16px">
          <!-- 审核员 -->
          <el-col :span="12">
            <div class="dist-panel">
              <div class="dist-panel-title">
                <el-icon><UserFilled /></el-icon>
                审核员（{{ distDialog.selectedAuditors.length }} / {{ distDialog.auditors.length }}）
              </div>
              <div class="dist-panel-body">
                <el-checkbox-group v-model="distDialog.selectedAuditors">
                  <div
                    v-for="user in distDialog.auditors"
                    :key="user.id"
                    class="dist-user-item"
                  >
                    <el-checkbox :label="user.id" :value="user.id">
                      {{ user.realName || user.username }}
                    </el-checkbox>
                  </div>
                </el-checkbox-group>
                <el-empty v-if="distDialog.auditors.length === 0" description="无审核员可用" :image-size="40" />
              </div>
            </div>
          </el-col>

          <!-- 复核员 -->
          <el-col :span="12">
            <div class="dist-panel">
              <div class="dist-panel-title">
                <el-icon><UserFilled /></el-icon>
                复核员（{{ distDialog.selectedReviewers.length }} / {{ distDialog.reviewers.length }}）
              </div>
              <div class="dist-panel-body">
                <el-checkbox-group v-model="distDialog.selectedReviewers">
                  <div
                    v-for="user in distDialog.reviewers"
                    :key="user.id"
                    class="dist-user-item"
                  >
                    <el-checkbox :label="user.id" :value="user.id">
                      {{ user.realName || user.username }}
                    </el-checkbox>
                  </div>
                </el-checkbox-group>
                <el-empty v-if="distDialog.reviewers.length === 0" description="无复核员可用" :image-size="40" />
              </div>
            </div>
          </el-col>
        </el-row>

        <el-form label-width="100px" style="margin-top: 16px">
          <el-form-item label="处理意见">
            <el-input
              v-model="distDialog.comment"
              type="textarea"
              :rows="2"
              maxlength="100"
              show-word-limit
              placeholder="可选：分发备注（最多100字）"
            />
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <el-button @click="distDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="handleDistribute" :disabled="distDialog.selectedAuditors.length === 0 && distDialog.selectedReviewers.length === 0">
          确定分发
        </el-button>
      </template>
    </el-dialog>

    <!-- 流程详情弹窗 -->
    <el-dialog v-model="detailVisible" title="流程详情" width="860px" destroy-on-close>
      <template #header>
        <div class="detail-header">
          <span class="detail-title">流程详情</span>
          <el-tag :type="getDetailStatusType(detailInstance?.status)" size="large">
            {{ getStatusText(detailInstance?.status) }}
          </el-tag>
        </div>
      </template>

      <div v-loading="detailLoading">
        <!-- 流程节点流转图 -->
        <div class="section-title">流程节点流转</div>
        <div class="flow-chain-wrap">
          <div class="flow-chain">
            <template v-for="(node, idx) in detailNodes" :key="node.id">
              <div
                class="flow-node-card"
                :class="[
                  'node-' + getNodeStatus(node.id).status,
                  node.id === detailInstance?.currentNodeId ? 'node-current' : ''
                ]"
              >
                <div class="node-order">{{ node.nodeOrder + 1 }}</div>
                <div class="node-body">
                  <div class="node-name">{{ node.nodeName }}</div>
                  <el-tag size="small" :type="getNodeTypeTag(node.nodeType)" effect="dark">
                    {{ getNodeTypeText(node.nodeType) }}
                  </el-tag>
                </div>
                <div v-if="getNodeStatus(node.id).handler" class="node-handler">
                  {{ getNodeStatus(node.id).handler }}
                </div>
                <div v-if="getNodeStatus(node.id).status === 'approved'" class="node-badge-approved">
                  <el-icon><Check /></el-icon>
                </div>
                <div v-if="getNodeStatus(node.id).status === 'rejected'" class="node-badge-rejected">
                  <el-icon><CloseBold /></el-icon>
                </div>
              </div>
              <div v-if="idx < detailNodes.length - 1" class="flow-connector" :class="getConnectorClass(node, detailNodes[idx + 1])">
                <div class="connector-line"></div>
                <div class="connector-arrow">▼</div>
              </div>
            </template>
          </div>
        </div>

        <el-divider />

        <!-- 表单字段值 -->
        <div class="section-title">表单数据</div>
        <el-descriptions :column="2" border v-if="detailFields.length > 0">
          <el-descriptions-item
            v-for="field in detailFields"
            :key="field.id"
            :label="field.fieldName"
          >
            {{ detailFormData[field.fieldName] ?? '-' }}
          </el-descriptions-item>
        </el-descriptions>
        <el-empty v-else description="暂无表单字段" :image-size="50" />

        <el-divider />

        <!-- 审批记录 -->
        <div class="section-title">审批记录</div>
        <el-timeline v-if="detailRecords.length > 0">
          <el-timeline-item
            v-for="record in detailRecords"
            :key="record.id"
            :timestamp="record.createTime"
            :type="getRecordTimelineType(record.action)"
            placement="top"
          >
            <div class="record-card">
              <span class="record-handler">{{ record.handlerName }}</span>
              <span class="record-node">[{{ record.nodeName }}]</span>
              <el-tag size="small" :type="getRecordTagType(record.action)">
                {{ getActionText(record.action) }}
              </el-tag>
            </div>
            <div v-if="record.comment" class="record-comment">{{ record.comment }}</div>
          </el-timeline-item>
        </el-timeline>
        <el-empty v-else description="暂无审批记录" :image-size="50" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { UserFilled, Check, CloseBold } from '@element-plus/icons-vue'
import { getTodoList, getFlowDetail, approveFlow, rejectFlow, getAssignableUsers, distributeFlow } from '@/api/flow'

const todoList = ref<any[]>([])

const handleDialog = reactive({
  visible: false,
  loading: false,
  instanceId: null as number | null,
  flowName: '',
  startUserName: '',
  comment: '',
  isStartNode: false,
  fields: [] as any[],
  formData: {} as Record<string, any>
})

const distDialog = reactive({
  visible: false,
  loading: false,
  instanceId: null as number | null,
  comment: '',
  auditors: [] as any[],
  reviewers: [] as any[],
  selectedAuditors: [] as number[],
  selectedReviewers: [] as number[],
  fields: [] as any[],
  formData: {} as Record<string, any>
})

// 详情弹窗
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailInstance = ref<any>(null)
const detailNodes = ref<any[]>([])
const detailFields = ref<any[]>([])
const detailRecords = ref<any[]>([])
const detailFormData = ref<Record<string, any>>({})

const loadTodoList = async () => {
  const res: any = await getTodoList({ pageNum: 1, pageSize: 100 })
  if (res.code === 200) {
    todoList.value = res.data.records
  }
}

const getNodeDisplayName = (row: any) => {
  return row._nodeName || '处理节点'
}

const getNodeTagType = (row: any) => {
  return row._nodeType === 'distribute' ? 'primary' : 'warning'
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

const showHandleDialog = async (row: any) => {
  // 加载流程详情以判断当前节点类型和获取表单数据
  const res: any = await getFlowDetail(row.id)
  if (res.code !== 200) {
    ElMessage.error('获取流程详情失败')
    return
  }
  const currentNode = (res.data.nodes || []).find((n: any) => n.id === row.currentNodeId)

  if (currentNode && currentNode.nodeType === 'distribute') {
    // 分发节点 → 显示分发对话框
    showDistributeDialog(row, res.data)
  } else {
    // 普通节点 → 显示审批对话框（含表单字段）
    const isStartNode = currentNode && currentNode.nodeType === 'start'
    const fields = res.data.fields || []
    const instance = res.data.instance

    // 解析已有表单数据
    let formData: Record<string, any> = {}
    if (instance.formData) {
      try {
        formData = JSON.parse(instance.formData)
      } catch (e) {
        formData = {}
      }
    }

    // 确保每个字段都有默认值
    for (const field of fields) {
      if (!(field.fieldName in formData)) {
        formData[field.fieldName] = ''
      }
    }

    handleDialog.visible = true
    handleDialog.loading = false
    handleDialog.instanceId = row.id
    handleDialog.flowName = row.flowName
    handleDialog.startUserName = row.startUserName
    handleDialog.comment = ''
    handleDialog.isStartNode = isStartNode
    handleDialog.fields = fields
    handleDialog.formData = formData
  }
}

const showDistributeDialog = async (row: any, detailData?: any) => {
  distDialog.visible = true
  distDialog.loading = true
  distDialog.instanceId = row.id
  distDialog.comment = ''
  distDialog.selectedAuditors = []
  distDialog.selectedReviewers = []

  // 解析表单字段与已填值（只读展示）
  const fields = (detailData && detailData.fields) || []
  const instance = detailData && detailData.instance
  let formData: Record<string, any> = {}
  if (instance && instance.formData) {
    try {
      formData = JSON.parse(instance.formData)
    } catch (e) {
      formData = {}
    }
  }
  for (const field of fields) {
    if (!(field.fieldName in formData)) {
      formData[field.fieldName] = ''
    }
  }
  distDialog.fields = fields
  distDialog.formData = formData

  try {
    const res: any = await getAssignableUsers(row.id)
    if (res.code === 200) {
      distDialog.auditors = res.data.auditors || []
      distDialog.reviewers = res.data.reviewers || []
    }
  } catch (e) {
    ElMessage.error('获取可分配用户失败')
  } finally {
    distDialog.loading = false
  }
}

const showDetail = async (row: any) => {
  detailVisible.value = true
  detailLoading.value = true
  try {
    const res: any = await getFlowDetail(row.id)
    if (res.code === 200) {
      const { instance, nodes, fields, records } = res.data
      detailInstance.value = instance
      detailNodes.value = nodes || []
      detailFields.value = fields || []
      detailRecords.value = records || []

      if (instance.formData) {
        try {
          detailFormData.value = JSON.parse(instance.formData)
        } catch (e) {
          detailFormData.value = {}
        }
      } else {
        detailFormData.value = {}
      }
    }
  } catch (e) {
    ElMessage.error('获取详情失败')
  } finally {
    detailLoading.value = false
  }
}

const getDetailStatusType = (status: string) => {
  const map: any = {
    'processing': 'warning',
    'approved': 'success',
    'rejected': 'danger'
  }
  return map[status] || 'info'
}

// 获取节点在流程中的执行状态
const getNodeStatus = (nodeId: number) => {
  const instance = detailInstance.value
  if (instance && nodeId === instance.currentNodeId) {
    return { status: 'current', handler: '' }
  }
  const record = detailRecords.value.find((r: any) => r.nodeId === nodeId)
  if (record) {
    if (record.action === 'approve' || record.action === 'start' || record.action === 'distribute') {
      return { status: 'approved', handler: record.handlerName }
    }
    if (record.action === 'reject') {
      return { status: 'rejected', handler: record.handlerName }
    }
  }
  return { status: 'waiting', handler: '' }
}

const getConnectorClass = (fromNode: any, toNode: any) => {
  const fromStatus = getNodeStatus(fromNode.id).status
  const toStatus = getNodeStatus(toNode.id).status
  if (fromStatus === 'approved' && (toStatus === 'current' || toStatus === 'approved' || toStatus === 'rejected')) {
    return 'connector-passed'
  }
  if (fromStatus === 'current') {
    return 'connector-active'
  }
  if (fromStatus === 'rejected') {
    return 'connector-rejected'
  }
  return ''
}

const getNodeTypeTag = (type: string) => {
  const map: any = {
    start: 'success',
    distribute: 'primary',
    audit: 'warning',
    review: 'info',
    leader: 'danger'
  }
  return map[type] || 'info'
}

const getNodeTypeText = (type: string) => {
  const map: any = {
    start: '发起',
    distribute: '分发',
    audit: '审核',
    review: '复核',
    leader: '领导审批'
  }
  return map[type] || type
}

const getActionText = (action: string) => {
  const map: any = {
    start: '发起',
    approve: '通过',
    reject: '驳回',
    distribute: '分发'
  }
  return map[action] || action
}

const getRecordTimelineType = (action: string) => {
  const map: any = { start: 'primary', distribute: 'primary', approve: 'success', reject: 'danger' }
  return map[action] || 'info'
}

const getRecordTagType = (action: string) => {
  const map: any = { start: '', distribute: '', approve: 'success', reject: 'danger' }
  return map[action] || 'info'
}

const handleApprove = async () => {
  // 补正（发起节点）时校验表单：必填项 + 长度上限
  if (handleDialog.isStartNode) {
    for (const field of handleDialog.fields) {
      const val = handleDialog.formData[field.fieldName]
      const str = val == null ? '' : String(val)
      if (field.required === 1 && !str.trim()) {
        ElMessage.error(`字段【${field.fieldName}】为必填项，请填写`)
        return
      }
      if ((field.fieldType === 'text' || field.fieldType === 'textarea') &&
          field.maxLength && Number(field.maxLength) > 0 && str.length > Number(field.maxLength)) {
        ElMessage.error(`字段【${field.fieldName}】长度不能超过${field.maxLength}字`)
        return
      }
    }
  }

  const formData = handleDialog.isStartNode ? { ...handleDialog.formData } : undefined
  const res: any = await approveFlow(handleDialog.instanceId!, handleDialog.comment, formData)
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

const handleDistribute = async () => {
  const res: any = await distributeFlow(distDialog.instanceId!, {
    auditorIds: distDialog.selectedAuditors,
    reviewerIds: distDialog.selectedReviewers
  })
  if (res.code === 200) {
    ElMessage.success('分发成功')
    distDialog.visible = false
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

.dist-panel {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
}

.dist-panel-title {
  background: #f5f7fa;
  padding: 10px 14px;
  font-weight: 600;
  font-size: 14px;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 6px;
}

.dist-panel-body {
  padding: 8px 14px 12px;
  max-height: 240px;
  overflow-y: auto;
}

.dist-user-item {
  padding: 6px 0;
  border-bottom: 1px solid #f2f3f5;
}

.dist-user-item:last-child {
  border-bottom: none;
}

/* 详情弹窗 */
.detail-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.detail-title {
  font-size: 18px;
  font-weight: 600;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  padding-left: 8px;
  border-left: 3px solid #667eea;
}

/* 流程节点链 */
.flow-chain-wrap {
  overflow-x: auto;
  padding: 12px 0;
}

.flow-chain {
  display: flex;
  align-items: flex-start;
  gap: 0;
}

.flow-node-card {
  position: relative;
  min-width: 110px;
  max-width: 130px;
  background: #f5f7fa;
  border: 2px solid #e4e7ed;
  border-radius: 8px;
  padding: 12px 10px 14px;
  text-align: center;
  transition: all 0.3s;
  flex-shrink: 0;
}

.flow-node-card.node-approved {
  background: #f0f9eb;
  border-color: #67c23a;
}

.flow-node-card.node-rejected {
  background: #fef0f0;
  border-color: #f56c6c;
}

.flow-node-card.node-current {
  background: #ecf5ff;
  border-color: #409eff;
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.2);
  animation: nodePulse 2s infinite;
}

@keyframes nodePulse {
  0%, 100% { box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.2); }
  50% { box-shadow: 0 0 0 6px rgba(64, 158, 255, 0.1); }
}

.node-order {
  position: absolute;
  top: -10px;
  left: 50%;
  transform: translateX(-50%);
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #667eea;
  color: white;
  font-size: 12px;
  font-weight: 600;
  line-height: 24px;
}

.node-body {
  margin-top: 4px;
}

.node-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 6px;
  word-break: break-all;
}

.node-handler {
  font-size: 12px;
  color: #909399;
  margin-top: 6px;
  line-height: 1.3;
}

.node-badge-approved {
  position: absolute;
  top: -8px;
  right: -6px;
  width: 22px;
  height: 22px;
  border-radius: 50%;
  background: #67c23a;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
}

.node-badge-rejected {
  position: absolute;
  top: -8px;
  right: -6px;
  width: 22px;
  height: 22px;
  border-radius: 50%;
  background: #f56c6c;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
}

/* 连接箭头 */
.flow-connector {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 40px;
  flex-shrink: 0;
  padding-top: 16px;
}

.connector-line {
  width: 100%;
  height: 3px;
  background: #dcdfe6;
  border-radius: 2px;
}

.connector-arrow {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.connector-passed .connector-line {
  background: #67c23a;
}
.connector-passed .connector-arrow {
  color: #67c23a;
}

.connector-active .connector-line {
  background: repeating-linear-gradient(90deg, #409eff 0px, #409eff 8px, transparent 8px, transparent 14px);
}
.connector-active .connector-arrow {
  color: #409eff;
}

.connector-rejected .connector-line {
  background: #f56c6c;
}
.connector-rejected .connector-arrow {
  color: #f56c6c;
}

/* 审批记录 */
.record-card {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.record-handler {
  font-weight: 600;
  color: #303133;
}

.record-node {
  font-size: 12px;
  color: #909399;
}

.record-comment {
  margin-top: 4px;
  font-size: 13px;
  color: #606266;
  line-height: 1.5;
}
</style>

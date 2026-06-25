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
      <el-table-column label="状态" width="160">
        <template #default="{ row }">
          <template v-if="row.status === 'processing'">
            <el-tag :type="getQueryNodeTagType(row)" size="small">{{ row._nodeName || '处理中' }}</el-tag>
          </template>
          <el-tag v-else :type="getStatusType(row.status)">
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

    <!-- 流程详情弹窗 -->
    <el-dialog v-model="detailVisible" title="流程详情" width="860px" destroy-on-close>
      <template #header>
        <div class="detail-header">
          <span class="detail-title">流程详情</span>
          <el-tag :type="getStatusType(detailInstance?.status)" size="large">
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
import { ref, onMounted } from 'vue'
import { getMyStarted, getMyHandled, getFlowDetail } from '@/api/flow'
import { ElMessage } from 'element-plus'
import { Check, CloseBold } from '@element-plus/icons-vue'

const activeTab = ref('started')
const dataList = ref<any[]>([])

// 详情弹窗
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailInstance = ref<any>(null)
const detailNodes = ref<any[]>([])
const detailFields = ref<any[]>([])
const detailRecords = ref<any[]>([])
const detailFormData = ref<Record<string, any>>({})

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

const getQueryNodeTagType = (row: any) => {
  const typeMap: any = { start: 'success', distribute: 'primary', audit: 'warning', review: 'info', leader: 'danger', end: 'info' }
  return typeMap[row._nodeType] || 'warning'
}

// ---- 详情弹窗 ----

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

      // 解析表单数据 JSON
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

// 获取节点在流程中的执行状态
const getNodeStatus = (nodeId: number) => {
  const instance = detailInstance.value
  // 当前节点
  if (instance && nodeId === instance.currentNodeId) {
    return { status: 'current', handler: '' }
  }
  // 查找该节点的审批记录
  const record = detailRecords.value.find((r: any) => r.nodeId === nodeId)
  if (record) {
    if (record.action === 'approve') {
      return { status: 'approved', handler: record.handlerName }
    }
    if (record.action === 'reject') {
      return { status: 'rejected', handler: record.handlerName }
    }
    if (record.action === 'start') {
      return { status: 'approved', handler: record.handlerName } // 发起当作已通过
    }
  }
  return { status: 'waiting', handler: '' }
}

// 连接线样式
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
    reject: '驳回'
  }
  return map[action] || action
}

const getRecordTimelineType = (action: string) => {
  const map: any = { start: 'primary', approve: 'success', reject: 'danger' }
  return map[action] || 'info'
}

const getRecordTagType = (action: string) => {
  const map: any = { start: '', approve: 'success', reject: 'danger' }
  return map[action] || 'info'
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
  /* justify-content: center;
  min-width: max-content; */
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
  background: #409eff;
  animation: connectorDash 1s infinite;
  background: repeating-linear-gradient(90deg, #409eff 0px, #409eff 8px, transparent 8px, transparent 14px);
}
.connector-active .connector-arrow {
  color: #409eff;
}

@keyframes connectorDash {
  0% { background-position: 0 0; }
  100% { background-position: 28px 0; }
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

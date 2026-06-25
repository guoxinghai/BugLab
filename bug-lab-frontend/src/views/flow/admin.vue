<template>
  <div class="flow-admin-page">
    <h1 class="page-title">流程管理</h1>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="keyword"
        placeholder="输入流程名称模糊搜索"
        clearable
        style="width: 280px"
        @keyup.enter="handleSearch"
        @clear="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-button type="primary" @click="handleSearch">
        <el-icon><Search /></el-icon>
        搜索
      </el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <!-- 表格 -->
    <el-table v-loading="loading" :data="dataList" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="flowName" label="流程名称" min-width="160" />
      <el-table-column prop="startUserName" label="发起人" width="120" />
      <el-table-column label="当前节点" width="160">
        <template #default="{ row }">
          <el-tag :type="getNodeTagType(row._nodeType)" size="small">{{ row._nodeName || '-' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="审批次数" width="100" align="center">
        <template #default="{ row }">
          {{ row._approvalCount ?? 0 }}
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="170" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="showDetail(row)">查看</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- 流程详情弹窗（复用 query.vue 模式） -->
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
        <div class="section-title">基本信息</div>
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="流程ID">{{ detailInstance?.id }}</el-descriptions-item>
          <el-descriptions-item label="流程名称">{{ detailInstance?.flowName }}</el-descriptions-item>
          <el-descriptions-item label="发起人">{{ detailInstance?.startUserName }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(detailInstance?.status)" size="small">
              {{ getStatusText(detailInstance?.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ detailInstance?.createTime }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ detailInstance?.updateTime }}</el-descriptions-item>
        </el-descriptions>

        <el-divider />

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

        <!-- 表单数据 -->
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
import { getAllProcessingFlows, getFlowDetail, deleteFlowInstance } from '@/api/flow'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check, CloseBold, Search } from '@element-plus/icons-vue'

const loading = ref(false)
const keyword = ref('')
const dataList = ref<any[]>([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 详情弹窗
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailInstance = ref<any>(null)
const detailNodes = ref<any[]>([])
const detailFields = ref<any[]>([])
const detailRecords = ref<any[]>([])
const detailFormData = ref<Record<string, any>>({})

const loadData = async () => {
  loading.value = true
  try {
    const res: any = await getAllProcessingFlows({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: keyword.value || undefined
    })
    if (res.code === 200) {
      dataList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

const handleReset = () => {
  keyword.value = ''
  pageNum.value = 1
  loadData()
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    `确定要删除流程【${row.flowName}】吗？删除后审批记录和分发记录也将一并清除，且不可恢复！`,
    '删除确认',
    {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning',
      confirmButtonClass: 'el-button--danger'
    }
  ).then(async () => {
    try {
      const res: any = await deleteFlowInstance(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadData()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (e) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 用户取消
  })
}

// ---- 详情弹窗（同 query.vue 模式） ----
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

// ---- 工具函数 ----
const getStatusType = (status: string) => {
  const map: any = { processing: '', approved: 'success', rejected: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status: string) => {
  const map: any = { pending: '待处理', processing: '处理中', approved: '已通过', rejected: '已驳回' }
  return map[status] || status
}

const getNodeTagType = (type: string) => {
  const map: any = { start: 'success', distribute: 'primary', audit: 'warning', review: 'info', leader: 'danger', end: 'info' }
  return map[type] || ''
}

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
  if (fromStatus === 'current') return 'connector-active'
  if (fromStatus === 'rejected') return 'connector-rejected'
  return ''
}

const getNodeTypeTag = (type: string) => {
  const map: any = { start: 'success', distribute: 'primary', audit: 'warning', review: 'info', leader: 'danger' }
  return map[type] || 'info'
}

const getNodeTypeText = (type: string) => {
  const map: any = { start: '发起', distribute: '分发', audit: '审核', review: '复核', leader: '领导审批' }
  return map[type] || type
}

const getActionText = (action: string) => {
  const map: any = { start: '发起', approve: '通过', reject: '驳回', distribute: '分发' }
  return map[action] || action
}

const getRecordTimelineType = (action: string) => {
  const map: any = { start: 'primary', approve: 'success', reject: 'danger', distribute: 'primary' }
  return map[action] || 'info'
}

const getRecordTagType = (action: string) => {
  const map: any = { start: '', approve: 'success', reject: 'danger', distribute: 'primary' }
  return map[action] || 'info'
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.flow-admin-page {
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

.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.pagination-wrap {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 详情弹窗样式（同 query.vue） */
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

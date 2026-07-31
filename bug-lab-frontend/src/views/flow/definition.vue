<template>
  <div class="flow-page">
    <h1 class="page-title">流程配置</h1>

    <!-- 流程列表 -->
    <div class="search-bar">
      <el-input v-model="search.flowName" placeholder="流程名称" style="width: 200px" clearable />
      <el-button type="primary" @click="loadFlows">搜索</el-button>
      <el-button type="primary" @click="showAddDialog">新建流程</el-button>
    </div>

    <el-table :data="flowList" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="flowName" label="流程名称" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '已上线' : '草稿' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="300">
        <template #default="{ row }">
          <el-button size="small" type="success" @click="handleDownload(row)">下载信息</el-button>
          <el-button v-if="row.status === 0" size="small" type="primary" @click="handlePublish(row.id)">上线</el-button>
          <el-button size="small" @click="showEditDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 流程设计器对话框 -->
    <el-dialog v-model="designer.visible" :title="`流程设计 - ${designer.flowName}`" width="90%" top="5vh">
      <div class="designer-container">
        <!-- 表单字段配置 -->
        <div class="form-config">
          <h3>表单字段配置</h3>
          <div v-for="(field, index) in designer.fields" :key="index" class="field-item">
            <el-input v-model="field.fieldName" placeholder="字段名称" style="width: 160px" />
            <el-select v-model="field.fieldType" placeholder="字段类型" style="width: 120px">
              <el-option label="文本" value="text" />
              <el-option label="日期" value="date" />
              <el-option label="多行文本" value="textarea" />
            </el-select>
            <el-input
              v-if="field.fieldType === 'text' || field.fieldType === 'textarea'"
              v-model="field.maxLength"
              type="number"
              :min="1"
              placeholder="长度上限"
              style="width: 110px"
            />
            <el-checkbox v-model="field.required" :true-value="1" :false-value="0">必填</el-checkbox>
            <el-button type="danger" size="small" @click="designer.fields.splice(index, 1)">删除</el-button>
          </div>
          <el-button type="primary" size="small" @click="designer.fields.push({ fieldName: '', fieldType: 'text', maxLength: null, required: 0 })">添加字段</el-button>
        </div>

        <!-- 节点配置 -->
        <div class="node-config">
          <h3>流程节点配置</h3>
          <div v-for="(node, index) in designer.nodes" :key="index" class="node-item">
            <span class="node-order">{{ index + 1 }}</span>
            <el-input v-model="node.nodeName" placeholder="节点名称" style="width: 150px" />
            <el-select v-model="node.nodeType" placeholder="节点类型" style="width: 150px" :disabled="index === 0">
              <el-option label="发起节点" value="start" />
              <el-option label="分发节点" value="distribute" />
              <el-option label="审批节点" value="audit" />
              <el-option label="复核节点" value="review" />
              <el-option label="领导节点" value="leader" />
            </el-select>
            <span class="role-hint">{{ getRoleHint(node.nodeType) }}</span>
            <el-button type="danger" size="small" @click="removeNode(index)">删除</el-button>
          </div>
          <el-button type="primary" size="small" @click="addNode">添加节点</el-button>
        </div>
      </div>

      <template #footer>
        <el-button @click="designer.visible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveDesign">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listFlows as listFlowsApi, addFlow, updateFlow, deleteFlow, publishFlow, getFlowNodes, saveFlowNodes } from '@/api/flow'
import { listRoles } from '@/api/role'

const flowList = ref<any[]>([])
const roleList = ref<any[]>([])

const search = reactive({
  flowName: ''
})

const designer = reactive({
  visible: false,
  flowId: null as number | null,
  flowName: '',
  fields: [] as any[],
  nodes: [] as any[]
})

const loadFlows = async () => {
  const res: any = await listFlowsApi({
    pageNum: 1,
    pageSize: 100,
    flowName: search.flowName
  })
  if (res.code === 200) {
    flowList.value = res.data.records
  }
}

const loadRoles = async () => {
  const res: any = await listRoles()
  if (res.code === 200) {
    roleList.value = res.data
  }
}

const showAddDialog = async () => {
  const { value: flowName } = await ElMessageBox.prompt('请输入流程名称', '新建流程', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputValidator: (val: string) => {
      if (!val || !val.trim()) return '流程名称不能为空'
      return true
    }
  }).catch(() => ({ value: null }))

  if (!flowName) return

  const res: any = await addFlow({ flowName: flowName.trim() })
  if (res.code === 200) {
    ElMessage.success('流程创建成功')
    loadFlows()
  }
}

const showEditDialog = (row: any) => {
  showDesigner(row)
}

// 节点类型对应的角色名称（需与数据库 sys_role.role_name 一致）
const nodeRoleMap: Record<string, string> = {
  start: '发起人',
  distribute: '分发员',
  audit: '审核员',
  review: '复核员',
  leader: '领导'
}

const getRoleHint = (nodeType: string) => {
  return nodeRoleMap[nodeType] || ''
}

const removeNode = (index: number) => {
  // 第一个节点（发起节点）不能删除
  if (index === 0) {
    ElMessage.warning('发起节点不能删除')
    return
  }
  designer.nodes.splice(index, 1)
}

const showDesigner = async (row: any) => {
  designer.visible = true
  designer.flowId = row.id
  designer.flowName = row.flowName

  // 加载已有配置
  const res: any = await getFlowNodes(row.id)
  if (res.code === 200) {
    designer.fields = res.data.fields || []
    designer.nodes = res.data.nodes || []
  }

  // 如果没有节点，默认添加一个发起节点
  if (designer.nodes.length === 0) {
    designer.nodes.push({
      nodeName: '发起节点',
      nodeType: 'start',
      roleId: null
    })
  }
}

const addNode = () => {
  designer.nodes.push({
    nodeName: '',
    nodeType: 'audit',
    roleId: null
  })
}

const handleSaveDesign = async () => {
  if (designer.nodes.length === 0) {
    ElMessage.warning('请至少配置一个发起节点')
    return
  }

  // 第一个节点强制为发起节点
  designer.nodes[0].nodeType = 'start'
  if (!designer.nodes[0].nodeName) {
    designer.nodes[0].nodeName = '发起节点'
  }

  // 自动分配顺序与角色ID
  designer.nodes.forEach((node) => {
    const roleName = nodeRoleMap[node.nodeType]
    if (roleName) {
      const role = roleList.value.find(r => r.roleName === roleName)
      if (role) node.roleId = role.id
    }
  })

  const res: any = await saveFlowNodes(designer.flowId!, {
    fields: designer.fields,
    nodes: designer.nodes
  })
  if (res.code === 200) {
    ElMessage.success('保存成功')
    designer.visible = false
    loadFlows()
  }
}

const handlePublish = async (id: number) => {
  await ElMessageBox.confirm('确定上线该流程？', '提示', { type: 'warning' })
  const res: any = await publishFlow(id)
  if (res.code === 200) {
    ElMessage.success('上线成功')
    loadFlows()
  }
}

const handleDownload = async (row: any) => {
  const res: any = await getFlowNodes(row.id)
  if (res.code !== 200) {
    ElMessage.error('获取流程信息失败')
    return
  }
  const fields: any[] = res.data.fields || []
  const nodes: any[] = res.data.nodes || []

  // 构建节点描述
  const nodeDesc = nodes.map((n, i) => ({
    顺序: i + 1,
    节点名称: n.nodeName,
    节点类型: nodeRoleMap[n.nodeType] || n.nodeType
  }))

  // 构建流转关系描述
  const flowPath: string[] = []
  const nodeNames = nodes.map(n => n.nodeName)
  for (let i = 0; i < nodeNames.length - 1; i++) {
    flowPath.push(`${nodeNames[i]} → ${nodeNames[i + 1]}`)
  }

  const jsonData = {
    流程名称: row.flowName,
    流程状态: row.status === 1 ? '已上线' : '草稿',
    流程ID: row.id,
    表单字段: fields.map(f => ({
      字段名称: f.fieldName,
      字段类型: f.fieldType === 'text' ? '文本' : f.fieldType === 'date' ? '日期' : f.fieldType === 'textarea' ? '多行文本' : f.fieldType,
      长度上限: (f.maxLength && Number(f.maxLength) > 0) ? Number(f.maxLength) + '字' : '不限制',
      是否必填: f.required === 1 ? '是' : '否'
    })),
    流程节点: nodeDesc,
    流转关系: flowPath,
    流程说明: `该流程共 ${nodes.length} 个节点，流转顺序为：${nodeNames.join(' → ')}`
  }

  const blob = new Blob([JSON.stringify(jsonData, null, 2)], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `流程-${row.flowName}.json`
  a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('下载成功')
}

const handleDelete = async (id: number) => {
  await ElMessageBox.confirm('确定删除该流程？', '提示', { type: 'warning' })
  const res: any = await deleteFlow(id)
  if (res.code === 200) {
    ElMessage.success('删除成功')
    loadFlows()
  }
}

onMounted(() => {
  loadFlows()
  loadRoles()
})
</script>

<style scoped>
.flow-page {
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
  gap: 12px;
  margin-bottom: 20px;
}

.designer-container {
  max-height: 70vh;
  overflow-y: auto;
}

.form-config, .node-config {
  margin-bottom: 24px;
}

.form-config h3, .node-config h3 {
  margin-bottom: 12px;
  color: #303133;
}

.field-item, .node-item {
  display: flex;
  gap: 12px;
  margin-bottom: 8px;
  align-items: center;
}

.node-order {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: #409eff;
  color: #fff;
  font-size: 12px;
  font-weight: 600;
  flex-shrink: 0;
}

.role-hint {
  font-size: 13px;
  color: #909399;
  min-width: 50px;
}
</style>

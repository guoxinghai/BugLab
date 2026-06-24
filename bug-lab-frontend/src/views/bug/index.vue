<template>
  <div class="bug-page">
    <h1 class="page-title">Bug 管理</h1>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="search.bugName" placeholder="Bug名称" style="width: 200px" clearable />
      <el-select v-model="search.bugType" placeholder="缺陷类型" style="width: 150px" clearable>
        <el-option label="UI异常" value="UI异常" />
        <el-option label="数据异常" value="数据异常" />
        <el-option label="接口异常" value="接口异常" />
        <el-option label="流程异常" value="流程异常" />
      </el-select>
      <el-button type="primary" @click="loadBugs">搜索</el-button>
      <el-button @click="resetSearch">重置</el-button>
      <el-button type="primary" @click="showAddDialog">新增Bug</el-button>
    </div>

    <!-- Bug列表 -->
    <el-table :data="bugList" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="bugName" label="Bug名称" />
      <el-table-column prop="bugType" label="缺陷类型" />
      <el-table-column prop="triggerLocation" label="触发位置" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-switch
            :model-value="row.status === 1"
            @change="handleToggle(row)"
            active-text="启用"
            inactive-text="禁用"
          />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="250">
        <template #default="{ row }">
          <el-button size="small" @click="showEditDialog(row)">编辑</el-button>
          <el-button size="small" @click="showBindDialog(row)">绑定位置</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialog.visible" :title="dialog.title" width="600px">
      <el-form :model="dialog.form" label-width="100px">
        <el-form-item label="Bug名称">
          <el-input v-model="dialog.form.bugName" />
        </el-form-item>
        <el-form-item label="缺陷类型">
          <el-select v-model="dialog.form.bugType" placeholder="请选择">
            <el-option label="UI异常" value="UI异常" />
            <el-option label="数据异常" value="数据异常" />
            <el-option label="接口异常" value="接口异常" />
            <el-option label="流程异常" value="流程异常" />
          </el-select>
        </el-form-item>
        <el-form-item label="触发位置">
          <el-input v-model="dialog.form.triggerLocation" placeholder="描述触发位置" />
        </el-form-item>
        <el-form-item label="表现效果">
          <el-input v-model="dialog.form.effectDescription" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="效果配置">
          <el-input v-model="dialog.form.effectConfig" type="textarea" :rows="3" placeholder="JSON格式的效果配置" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>

    <!-- 绑定位置对话框 -->
    <el-dialog v-model="bindDialog.visible" title="绑定触发位置" width="600px">
      <div v-for="(binding, index) in bindDialog.bindings" :key="index" class="binding-item">
        <el-select v-model="binding.targetType" placeholder="目标类型" style="width: 150px">
          <el-option label="页面" value="page" />
          <el-option label="流程节点" value="flow_node" />
          <el-option label="API接口" value="api" />
        </el-select>
        <el-input v-model="binding.targetId" placeholder="目标ID/路径" style="width: 250px" />
        <el-button type="danger" size="small" @click="bindDialog.bindings.splice(index, 1)">删除</el-button>
      </div>
      <el-button type="primary" size="small" @click="bindDialog.bindings.push({ targetType: 'page', targetId: '' })">添加绑定</el-button>

      <template #footer>
        <el-button @click="bindDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveBindings">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listBugs as listBugsApi, addBug, updateBug, deleteBug, toggleBug, bindBug } from '@/api/bug'

const bugList = ref<any[]>([])

const search = reactive({
  bugName: '',
  bugType: ''
})

const dialog = reactive({
  visible: false,
  title: '',
  form: {
    id: null as number | null,
    bugName: '',
    bugType: '',
    triggerLocation: '',
    effectDescription: '',
    effectConfig: ''
  }
})

const bindDialog = reactive({
  visible: false,
  bugId: null as number | null,
  bindings: [] as any[]
})

const loadBugs = async () => {
  const res: any = await listBugsApi({
    pageNum: 1,
    pageSize: 100,
    bugName: search.bugName,
    bugType: search.bugType
  })
  if (res.code === 200) {
    bugList.value = res.data.records
  }
}

const resetSearch = () => {
  search.bugName = ''
  search.bugType = ''
  loadBugs()
}

const showAddDialog = () => {
  dialog.title = '新增Bug'
  dialog.form = { id: null, bugName: '', bugType: '', triggerLocation: '', effectDescription: '', effectConfig: '' }
  dialog.visible = true
}

const showEditDialog = (row: any) => {
  dialog.title = '编辑Bug'
  dialog.form = { ...row }
  dialog.visible = true
}

const handleSave = async () => {
  let res
  if (dialog.form.id) {
    res = await updateBug(dialog.form.id, dialog.form)
  } else {
    res = await addBug(dialog.form)
  }
  if ((res as any).code === 200) {
    ElMessage.success('保存成功')
    dialog.visible = false
    loadBugs()
  }
}

const handleToggle = async (row: any) => {
  const newStatus = row.status === 1 ? 0 : 1
  const res: any = await toggleBug(row.id, newStatus)
  if (res.code === 200) {
    ElMessage.success(newStatus === 1 ? '已启用' : '已禁用')
    row.status = newStatus
  }
}

const handleDelete = async (id: number) => {
  await ElMessageBox.confirm('确定删除该Bug？', '提示', { type: 'warning' })
  const res: any = await deleteBug(id)
  if (res.code === 200) {
    ElMessage.success('删除成功')
    loadBugs()
  }
}

const showBindDialog = (row: any) => {
  bindDialog.visible = true
  bindDialog.bugId = row.id
  bindDialog.bindings = [{ targetType: 'page', targetId: '' }]
}

const handleSaveBindings = async () => {
  const res: any = await bindBug({
    bugId: bindDialog.bugId,
    bindings: bindDialog.bindings
  })
  if (res.code === 200) {
    ElMessage.success('绑定成功')
    bindDialog.visible = false
  }
}

onMounted(() => {
  loadBugs()
})
</script>

<style scoped>
.bug-page {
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
  flex-wrap: wrap;
}

.binding-item {
  display: flex;
  gap: 12px;
  margin-bottom: 8px;
  align-items: center;
}
</style>

<template>
  <div class="user-page">
    <h1 class="page-title">用户管理</h1>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="search.name" placeholder="姓名搜索" style="width: 200px" clearable />
      <el-select v-model="search.roleId" placeholder="角色筛选" style="width: 150px" clearable>
        <el-option v-for="role in roleList" :key="role.id" :label="role.roleName" :value="role.id" />
      </el-select>
      <el-select v-model="search.status" placeholder="状态筛选" style="width: 150px" clearable>
        <el-option label="启用" :value="1" />
        <el-option label="禁用" :value="0" />
      </el-select>
      <el-button type="primary" @click="loadUsers">搜索</el-button>
      <el-button @click="resetSearch">重置</el-button>
      <el-button type="primary" @click="showAddDialog">新增用户</el-button>
    </div>

    <!-- 用户表格 -->
    <el-table :data="userList" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="realName" label="姓名" />
      <el-table-column label="角色">
        <template #default="{ row }">
          <el-tag v-for="role in row.roles" :key="role.id" style="margin-right: 4px">
            {{ role.roleName }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="280">
        <template #default="{ row }">
          <el-button size="small" @click="showAssignRoleDialog(row)">分配角色</el-button>
          <el-button size="small" @click="showEditDialog(row)">编辑</el-button>
          <el-button size="small" type="warning" @click="handleResetPwd(row.id)">重置密码</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="pagination.pageNum"
      v-model:page-size="pagination.pageSize"
      :total="pagination.total"
      layout="total, prev, pager, next, jumper"
      @current-change="loadUsers"
      @size-change="loadUsers"
    />

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialog.visible" :title="dialog.title" width="500px">
      <el-form :model="dialog.form" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="dialog.form.username" :disabled="dialog.type === 'edit'" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="dialog.form.realName" />
        </el-form-item>
        <el-form-item v-if="dialog.type === 'add'" label="密码">
          <el-input v-model="dialog.form.password" type="password" placeholder="默认123456" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="dialog.form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配角色对话框 -->
    <el-dialog v-model="roleDialog.visible" title="分配角色" width="500px">
      <el-checkbox-group v-model="roleDialog.selectedRoles">
        <el-checkbox v-for="role in roleList" :key="role.id" :label="role.id">
          {{ role.roleName }}
        </el-checkbox>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="roleDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="handleAssignRoles">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listUsers as listUsersApi, addUser, updateUser, deleteUser, resetPassword, assignRoles } from '@/api/user'
import { listRoles } from '@/api/role'

const userList = ref<any[]>([])
const roleList = ref<any[]>([])

const search = reactive({
  name: '',
  roleId: undefined as number | undefined,
  status: undefined as number | undefined
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

interface UserForm {
  id: number | null
  username: string
  realName: string
  password?: string
  status: number
}

const dialog = reactive({
  visible: false,
  title: '',
  type: 'add',
  form: {
    id: null as number | null,
    username: '',
    realName: '',
    password: '',
    status: 1
  } as UserForm
})

const roleDialog = reactive({
  visible: false,
  userId: null as number | null,
  selectedRoles: [] as number[]
})

const loadUsers = async () => {
  const res: any = await listUsersApi({
    pageNum: pagination.pageNum,
    pageSize: pagination.pageSize,
    name: search.name,
    roleId: search.roleId,
    status: search.status
  })
  if (res.code === 200) {
    userList.value = res.data.records
    pagination.total = res.data.total
  }
}

const loadRoles = async () => {
  const res: any = await listRoles()
  if (res.code === 200) {
    roleList.value = res.data
  }
}

const resetSearch = () => {
  search.name = ''
  search.roleId = undefined
  search.status = undefined
  loadUsers()
}

const showAddDialog = () => {
  dialog.type = 'add'
  dialog.title = '新增用户'
  dialog.form = { id: null, username: '', realName: '', password: '', status: 1 }
  dialog.visible = true
}

const showEditDialog = (row: any) => {
  dialog.type = 'edit'
  dialog.title = '编辑用户'
  dialog.form = { id: row.id, username: row.username, realName: row.realName, status: row.status }
  dialog.visible = true
}

const handleSave = async () => {
  let res
  if (dialog.type === 'add') {
    res = await addUser(dialog.form)
  } else {
    res = await updateUser(dialog.form.id!, dialog.form)
  }

  if ((res as any).code === 200) {
    ElMessage.success('保存成功')
    dialog.visible = false
    loadUsers()
  }
}

const handleResetPwd = async (id: number) => {
  await ElMessageBox.confirm('确定重置密码为123456？', '提示', { type: 'warning' })
  const res: any = await resetPassword(id)
  if (res.code === 200) {
    ElMessage.success('密码已重置')
  }
}

const handleDelete = async (id: number) => {
  await ElMessageBox.confirm('确定删除该用户？', '提示', { type: 'warning' })
  const res: any = await deleteUser(id)
  if (res.code === 200) {
    ElMessage.success('删除成功')
    loadUsers()
  }
}

const showAssignRoleDialog = (row: any) => {
  roleDialog.userId = row.id
  roleDialog.selectedRoles = row.roles ? row.roles.map((r: any) => r.id) : []
  roleDialog.visible = true
}

const handleAssignRoles = async () => {
  const res: any = await assignRoles(roleDialog.userId!, roleDialog.selectedRoles)
  if (res.code === 200) {
    ElMessage.success('角色分配成功')
    roleDialog.visible = false
    loadUsers()
  }
}

onMounted(() => {
  loadUsers()
  loadRoles()
})
</script>

<style scoped>
.user-page {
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

.el-table {
  margin-bottom: 20px;
}
</style>

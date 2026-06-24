<template>
  <div class="role-page">
    <h1 class="page-title">角色权限管理</h1>

    <div class="role-layout">
      <!-- 角色列表 -->
      <div class="role-list">
        <h3>角色列表</h3>
        <el-menu :default-active="selectedRoleId?.toString()" @select="handleRoleSelect">
          <el-menu-item v-for="role in roleList" :key="role.id" :index="role.id.toString()">
            <el-icon><User /></el-icon>
            <span>{{ role.roleName }}</span>
            <el-tag v-if="role.roleType === 1" size="small" type="info">预置</el-tag>
          </el-menu-item>
        </el-menu>
      </div>

      <!-- 菜单权限 -->
      <div class="menu-permission">
        <h3>菜单权限 - {{ selectedRoleName }}</h3>
        <el-tree
          ref="menuTreeRef"
          :data="menuTree"
          :props="{ children: 'children', label: 'menuName' }"
          show-checkbox
          node-key="id"
          default-expand-all
        />
        <div class="tree-actions">
          <el-button @click="handleCheckAll">全选</el-button>
          <el-button @click="handleUncheckAll">清空</el-button>
          <el-button type="primary" @click="handleSaveMenus">保存</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listRoles, getAllMenus, getMenusByRoleId, assignMenus } from '@/api/role'

const roleList = ref<any[]>([])
const selectedRoleId = ref<number | null>(null)
const selectedRoleName = ref('')
const menuTree = ref<any[]>([])
const menuTreeRef = ref()

const loadRoles = async () => {
  const res: any = await listRoles()
  if (res.code === 200) {
    roleList.value = res.data
    if (res.data.length > 0) {
      handleRoleSelect(res.data[0].id.toString())
    }
  }
}

// 从后端获取真实菜单树
const loadMenuTree = async () => {
  const res: any = await getAllMenus()
  if (res.code === 200) {
    // 后端可能返回扁平列表或树形结构，统一处理
    const data = res.data || []
    if (data.length > 0 && data[0].children !== undefined) {
      // 已经是树形结构
      menuTree.value = data
    } else {
      // 扁平列表，需要构建树
      menuTree.value = buildTree(data)
    }
  }
}

const buildTree = (menus: any[]) => {
  const tree: any[] = []
  const map: any = {}
  menus.forEach((m: any) => {
    map[m.id] = { ...m, children: [] }
  })
  menus.forEach((m: any) => {
    if (m.parentId === 0) {
      tree.push(map[m.id])
    } else if (map[m.parentId]) {
      map[m.parentId].children.push(map[m.id])
    }
  })
  return tree
}

const handleRoleSelect = async (roleId: string) => {
  selectedRoleId.value = parseInt(roleId)
  const role = roleList.value.find(r => r.id === selectedRoleId.value)
  selectedRoleName.value = role?.roleName || ''

  // 从后端加载真实菜单树和已选菜单
  await loadMenuTree()
  await loadRoleMenus(selectedRoleId.value)
}

const loadRoleMenus = async (roleId: number) => {
  const res: any = await getMenusByRoleId(roleId)
  if (res.code === 200) {
    // 递归提取所有节点ID（含子节点），确保树节点正确勾选
    const checkedIds = getAllMenuIds(res.data || [])
    menuTreeRef.value?.setCheckedKeys(checkedIds)
  }
}

const handleCheckAll = () => {
  const allIds = getAllMenuIds(menuTree.value)
  menuTreeRef.value?.setCheckedKeys(allIds)
}

const handleUncheckAll = () => {
  menuTreeRef.value?.setCheckedKeys([])
}

const getAllMenuIds = (menus: any[]): number[] => {
  const ids: number[] = []
  menus.forEach(menu => {
    ids.push(menu.id)
    if (menu.children) {
      ids.push(...getAllMenuIds(menu.children))
    }
  })
  return ids
}

const handleSaveMenus = async () => {
  // getCheckedKeys(false) 返回所有勾选节点（含父节点），避免因缺少父节点导致菜单树无法构建
  const checkedLeafKeys = menuTreeRef.value?.getCheckedKeys() // 只勾选叶子时也会返回叶子ID
  const halfCheckedKeys = menuTreeRef.value?.getHalfCheckedKeys()
  // 合并叶子节点+半选节点+手动展开所有节点确保父节点也被包含
  const allCheckedKeys = [...new Set([...checkedLeafKeys, ...halfCheckedKeys])]
  // 确保所有选中叶子的祖先节点也包含在内
  const ancestorIds = getAncestorIds(menuTree.value, allCheckedKeys)
  const finalKeys = [...new Set([...allCheckedKeys, ...ancestorIds])]
  const res: any = await assignMenus(selectedRoleId.value!, finalKeys)
  if (res.code === 200) {
    ElMessage.success('保存成功')
  }
}

const getAncestorIds = (tree: any[], targetIds: number[]): number[] => {
  const result: number[] = []
  const findAncestors = (nodes: any[], path: number[]) => {
    for (const node of nodes) {
      const currentPath = [...path, node.id]
      if (targetIds.includes(node.id)) {
        // 把路径上的所有祖先（不包括自己）加入结果
        result.push(...path)
      }
      if (node.children) {
        findAncestors(node.children, currentPath)
      }
    }
  }
  findAncestors(tree, [])
  return result
}

onMounted(() => {
  loadRoles()
})
</script>

<style scoped>
.role-page {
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

.role-layout {
  display: flex;
  gap: 24px;
}

.role-list {
  width: 250px;
  border-right: 1px solid #e6e6e6;
  padding-right: 24px;
}

.role-list h3 {
  margin-bottom: 12px;
  color: #303133;
}

.menu-permission {
  flex: 1;
}

.menu-permission h3 {
  margin-bottom: 12px;
  color: #303133;
}

.tree-actions {
  margin-top: 16px;
  display: flex;
  gap: 8px;
}
</style>

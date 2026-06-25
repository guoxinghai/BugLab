<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '210px'" class="layout-aside">
      <div class="logo">
        <span v-show="!isCollapse" class="logo-text">BugLab</span>
        <span v-show="isCollapse" class="logo-text">B</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
      >
        <template v-for="menu in menuList" :key="menu.id">
          <!-- 有子菜单 -->
          <el-sub-menu v-if="menu.children && menu.children.length > 0" :index="`/${menu.menuPath}`">
            <template #title>
              <el-icon><component :is="menu.menuIcon" /></el-icon>
              <span>{{ menu.menuName }}</span>
            </template>
            <el-menu-item
              v-for="child in menu.children"
              :key="child.id"
              :index="`/${menu.menuPath}/${child.menuPath}`"
            >
              <el-icon><component :is="child.menuIcon" /></el-icon>
              <span>{{ child.menuName }}</span>
            </el-menu-item>
          </el-sub-menu>

          <!-- 无子菜单 -->
          <el-menu-item v-else :index="`/${menu.menuPath}`">
            <el-icon><component :is="menu.menuIcon" /></el-icon>
            <span>{{ menu.menuName }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <!-- 主内容区 -->
    <el-container>
      <!-- 顶部导航 -->
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
        </div>

        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-icon><User /></el-icon>
              {{ userInfo?.realName || '用户' }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区 -->
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import { getUserInfo } from '@/api/user'
import { Fold, Expand, User, ArrowDown } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const isCollapse = ref(false)
const userInfo = ref<any>(null)

const activeMenu = computed(() => route.path)

// sessionStorage 每个标签页独立，支持多标签页同时登录不同账号
const storage = window.sessionStorage

const menuList = ref<any[]>([])
let isRefreshing = false

// 从缓存恢复用户信息
const restoreUserFromCache = () => {
  const storedUser = storage.getItem('userInfo')
  if (storedUser) {
    try {
      userInfo.value = JSON.parse(storedUser)
    } catch (e) { /* ignore */ }
  }
}

// 从缓存快速构建初始菜单（避免白屏）
const loadMenusFromCache = () => {
  const storedMenus = storage.getItem('menus')
  if (storedMenus) {
    try {
      const menus = JSON.parse(storedMenus)
      if (Array.isArray(menus) && menus.length > 0) {
        menuList.value = buildMenuTree(menus)
      }
    } catch (e) {
      console.error('菜单缓存解析失败', e)
    }
  }
}

// 从后端刷新最新菜单权限
const refreshMenusFromServer = async () => {
  if (isRefreshing) return
  isRefreshing = true
  try {
    const res: any = await getUserInfo()
    if (res.code === 200 && res.data) {
      userInfo.value = res.data.user
      const menus = res.data.menus || []
      // 始终更新缓存和菜单树（空数组也要更新，避免缓存脏数据）
      storage.setItem('menus', JSON.stringify(menus))
      storage.setItem('userInfo', JSON.stringify(res.data.user))
      menuList.value = buildMenuTree(menus)
    }
  } catch (e) {
    // 请求失败时降级使用缓存
    console.error('刷新菜单失败，使用缓存', e)
  } finally {
    isRefreshing = false
  }
}

onMounted(async () => {
  restoreUserFromCache()
  loadMenusFromCache()
  await refreshMenusFromServer()
})

// 监听路由变化，每次页面切换都刷新菜单权限
// 这样管理员分配菜单权限后，用户无需刷新浏览器就能看到
watch(
  () => route.path,
  () => {
    refreshMenusFromServer()
  }
)

const buildMenuTree = (menus: any[]) => {
  const tree: any[] = []
  const map: any = {}

  // 先建立映射
  menus.forEach(menu => {
    map[menu.id] = { ...menu, children: [] }
  })

  // 构建树
  menus.forEach(menu => {
    if (menu.parentId === 0) {
      tree.push(map[menu.id])
    } else {
      if (map[menu.parentId]) {
        map[menu.parentId].children.push(map[menu.id])
      }
    }
  })

  return tree
}

const handleCommand = (command: string) => {
  if (command === 'logout') {
    authStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.layout-aside {
  background-color: #304156;
  transition: width 0.3s;
}

.logo {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 20px;
  font-weight: 600;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.logo-text {
  color: white;
}

.layout-header {
  background: white;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
}

.user-info {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
}

.layout-main {
  background: #f0f2f5;
  padding: 20px;
}
</style>

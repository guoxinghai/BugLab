import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/store/auth'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue')
  },
  {
    path: '/',
    component: () => import('@/views/layout/index.vue'),
    children: [
      {
        path: '',
        redirect: '/dashboard'
      },
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', requireAuth: true }
      },
      {
        path: 'system/user',
        name: 'User',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '用户管理', requireAuth: true }
      },
      {
        path: 'system/role',
        name: 'Role',
        component: () => import('@/views/role/index.vue'),
        meta: { title: '角色权限', requireAuth: true }
      },
      {
        path: 'flow/definition',
        name: 'FlowDefinition',
        component: () => import('@/views/flow/definition.vue'),
        meta: { title: '流程配置', requireAuth: true }
      },
      {
        path: 'flow/start',
        name: 'FlowStart',
        component: () => import('@/views/flow/start.vue'),
        meta: { title: '发起流程', requireAuth: true }
      },
      {
        path: 'flow/todo',
        name: 'FlowTodo',
        component: () => import('@/views/flow/todo.vue'),
        meta: { title: '我的待办', requireAuth: true }
      },
      {
        path: 'flow/query',
        name: 'FlowQuery',
        component: () => import('@/views/flow/query.vue'),
        meta: { title: '流程查询', requireAuth: true }
      },
      {
        path: 'flow/admin',
        name: 'FlowAdmin',
        component: () => import('@/views/flow/admin.vue'),
        meta: { title: '流程管理', requireAuth: true }
      },
      {
        path: 'intro',
        name: 'Intro',
        component: () => import('@/views/intro/index.vue'),
        meta: { title: '平台介绍', requireAuth: true }
      },
      {
        path: 'bug/list',
        name: 'Bug',
        component: () => import('@/views/bug/index.vue'),
        meta: { title: 'Bug管理', requireAuth: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()

  if (to.meta.requireAuth && !authStore.token) {
    next('/login')
  } else {
    next()
  }
})

export default router

import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, getUserInfo as getUserInfoApi } from '@/api/user'

// sessionStorage 每个标签页独立，支持多标签页同时登录不同账号
const storage = window.sessionStorage

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string>(storage.getItem('token') || '')
  const userInfo = ref<any>(null)
  const menus = ref<any[]>([])
  const roles = ref<any[]>([])

  const login = async (username: string, password: string) => {
    const res: any = await loginApi({ username, password })
    if (res.code === 200) {
      token.value = res.data.token
      userInfo.value = res.data.user
      roles.value = res.data.roles
      menus.value = res.data.menus

      storage.setItem('token', res.data.token)
      storage.setItem('userInfo', JSON.stringify(res.data.user))
      storage.setItem('menus', JSON.stringify(res.data.menus))

      return true
    }
    return false
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    menus.value = []
    roles.value = []
    storage.removeItem('token')
    storage.removeItem('userInfo')
    storage.removeItem('menus')
  }

  // 从服务端刷新用户信息和菜单权限（获取所有角色的菜单）
  const getMenus = async () => {
    try {
      const res: any = await getUserInfoApi()
      if (res.code === 200) {
        userInfo.value = res.data.user
        roles.value = res.data.roles
        menus.value = res.data.menus || []
        storage.setItem('userInfo', JSON.stringify(res.data.user))
        storage.setItem('menus', JSON.stringify(res.data.menus))
      }
    } catch (e) {
      console.error('刷新菜单失败', e)
    }
  }

  return {
    token,
    userInfo,
    menus,
    roles,
    login,
    logout,
    getMenus
  }
})

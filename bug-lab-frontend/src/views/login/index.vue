<template>
  <div class="login-container">
    <div class="login-card">
      <h1 class="title">BugLab</h1>
      <p class="subtitle">测试练习平台</p>

      <el-form :model="form" :rules="rules" ref="formRef" class="login-form">
        <el-form-item prop="username">
          <el-popover
            :visible="showAccountPopover"
            placement="bottom-start"
            :width="accountPopoverWidth"
            trigger="click"
            @show="onPopoverShow"
            @hide="showAccountPopover = false"
          >
            <template #reference>
              <el-input
                ref="usernameInputRef"
                v-model="form.username"
                placeholder="用户名"
                size="large"
                @focus="onUsernameFocus"
                @blur="onUsernameBlur"
                @clear="showAccountPopover = false"
              >
                <template #prefix>
                  <el-icon><User /></el-icon>
                </template>
              </el-input>
            </template>
            <div class="account-history" v-if="accountHistory.length > 0">
              <div class="history-title">最近登录</div>
              <div
                v-for="(item, idx) in accountHistory"
                :key="idx"
                class="history-item"
                :class="{ 'history-item-active': item.username === form.username }"
                @mousedown.prevent="selectAccount(item)"
              >
                <span class="history-username">{{ item.username }}</span>
                <el-button
                  v-if="item.savedPassword"
                  class="history-delete"
                  link
                  type="danger"
                  size="small"
                  @mousedown.stop
                  @click.stop="removeAccount(item.username)"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
            <div v-else class="account-history-empty">暂无历史账号</div>
          </el-popover>
        </el-form-item>

        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password>
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item>
          <el-checkbox v-model="rememberPwd" label="记住密码" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" size="large" class="login-btn" @click="handleLogin">登录</el-button>
        </el-form-item>
      </el-form>

      <p class="footer">BugLab &copy; 2024</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import { ElMessage } from 'element-plus'
import { User, Lock, Delete } from '@element-plus/icons-vue'

interface AccountItem {
  username: string
  savedPassword?: string // base64 编码的密码
}

const STORAGE_KEY_ACCOUNTS = 'loginAccounts'
const STORAGE_KEY_HISTORY = 'loginHistory'

const router = useRouter()
const authStore = useAuthStore()
const formRef = ref()
const usernameInputRef = ref()

const form = reactive({
  username: '',
  password: ''
})

const rememberPwd = ref(false)
const showAccountPopover = ref(false)
const accountPopoverWidth = ref(360)
const accountHistory = ref<AccountItem[]>([])

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

// 加载所有已保存账号
const loadSavedAccounts = (): Record<string, { password?: string }> => {
  const raw = localStorage.getItem(STORAGE_KEY_ACCOUNTS)
  if (raw) {
    try { return JSON.parse(raw) } catch (e) { /* ignore */ }
  }
  return {}
}

// 保存账号凭据
const saveAccountCredentials = (username: string, password: string) => {
  const accounts = loadSavedAccounts()
  accounts[username] = rememberPwd.value ? { password: btoa(password) } : {}
  localStorage.setItem(STORAGE_KEY_ACCOUNTS, JSON.stringify(accounts))
}

// 加载登录历史记录
const loadLoginHistory = (): string[] => {
  const raw = localStorage.getItem(STORAGE_KEY_HISTORY)
  if (raw) {
    try { return JSON.parse(raw) } catch (e) { /* ignore */ }
  }
  return []
}

// 保存登录历史（去重，最近登录排前面，最多保留10个）
const saveLoginHistory = (username: string) => {
  let history = loadLoginHistory()
  history = history.filter(u => u !== username)
  history.unshift(username)
  if (history.length > 10) history = history.slice(0, 10)
  localStorage.setItem(STORAGE_KEY_HISTORY, JSON.stringify(history))
}

// 构建带密码标记的账号列表
const buildAccountHistory = () => {
  const history = loadLoginHistory()
  const accounts = loadSavedAccounts()
  accountHistory.value = history.map(username => ({
    username,
    savedPassword: accounts[username]?.password || undefined
  }))
}

// 同步 popover 宽度到输入框宽度
const syncPopoverWidth = () => {
  const el = usernameInputRef.value?.$el || usernameInputRef.value?.input
  if (el) {
    accountPopoverWidth.value = el.offsetWidth || 360
  }
}

const onPopoverShow = () => {
  syncPopoverWidth()
}

const onUsernameFocus = () => {
  buildAccountHistory()
  syncPopoverWidth()
  showAccountPopover.value = true
}

const onUsernameBlur = () => {
  // 延迟关闭，让点击事件先触发
  setTimeout(() => {
    showAccountPopover.value = false
  }, 200)
}

// 从历史列表选择账号
const selectAccount = (item: AccountItem) => {
  form.username = item.username
  if (item.savedPassword) {
    form.password = atob(item.savedPassword)
    rememberPwd.value = true
  } else {
    form.password = ''
    rememberPwd.value = false
  }
  showAccountPopover.value = false
}

// 删除历史账号
const removeAccount = (username: string) => {
  let history = loadLoginHistory()
  history = history.filter(u => u !== username)
  localStorage.setItem(STORAGE_KEY_HISTORY, JSON.stringify(history))
  const accounts = loadSavedAccounts()
  delete accounts[username]
  localStorage.setItem(STORAGE_KEY_ACCOUNTS, JSON.stringify(accounts))
  buildAccountHistory()
}

// 恢复上次登录的账号（最新的历史记录）
const restoreLastAccount = () => {
  const history = loadLoginHistory()
  if (history.length > 0) {
    const lastUsername = history[0]
    const accounts = loadSavedAccounts()
    form.username = lastUsername
    if (accounts[lastUsername]?.password) {
      form.password = atob(accounts[lastUsername].password!)
      rememberPwd.value = true
    }
  }
}

const handleLogin = async () => {
  await formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      const success = await authStore.login(form.username, form.password)
      if (success) {
        saveAccountCredentials(form.username, form.password)
        saveLoginHistory(form.username)
        ElMessage.success('登录成功')
        router.push('/dashboard')
      } else {
        ElMessage.error('用户名或密码错误')
      }
    }
  })
}

onMounted(() => {
  restoreLastAccount()
})
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-card {
  width: 400px;
  padding: 40px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  text-align: center;
}

.title {
  font-size: 32px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.subtitle {
  font-size: 18px;
  color: #606266;
  margin-bottom: 32px;
}

.login-form {
  margin-top: 20px;
}

.login-btn {
  width: 100%;
}

.footer {
  margin-top: 24px;
  font-size: 12px;
  color: #909399;
}
</style>

<style>
/* 账号历史下拉（非 scoped，popover 挂载在 body 下） */
.account-history {
  max-height: 240px;
  overflow-y: auto;
}

.history-title {
  font-size: 12px;
  color: #909399;
  padding: 4px 0 8px;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 4px;
}

.history-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  border-radius: 4px;
  cursor: pointer;
  transition: background 0.15s;
}

.history-item:hover {
  background: #f0f2ff;
}

.history-item-active {
  background: #ecf0ff;
  color: #667eea;
}

.history-username {
  font-size: 14px;
}

.history-delete {
  opacity: 0;
  transition: opacity 0.15s;
}

.history-item:hover .history-delete {
  opacity: 1;
}

.account-history-empty {
  font-size: 13px;
  color: #c0c4cc;
  text-align: center;
  padding: 12px 0;
}
</style>

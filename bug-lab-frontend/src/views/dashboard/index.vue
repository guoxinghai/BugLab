<template>
  <div class="dashboard">
    <h1 class="page-title">首页</h1>

    <div class="stat-cards">
      <div class="stat-card">
        <div class="stat-icon user-icon">
          <el-icon><User /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">128</div>
          <div class="stat-label">用户总数</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon flow-icon">
          <el-icon><Document /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">24</div>
          <div class="stat-label">流程总数</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon bug-icon">
          <el-icon><WarningFilled /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">56</div>
          <div class="stat-label">Bug总数</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon todo-icon">
          <el-icon><Bell /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">12</div>
          <div class="stat-label">待办事项</div>
        </div>
      </div>
    </div>

    <div class="welcome-card">
      <h2>欢迎使用 BugLab 测试练习平台</h2>
      <p>本平台为 Bug 模拟测试练习平台，支持管理员自定义植入 Bug，供测试人员进行缺陷发现练习。</p>
    </div>
  </div>
</template>

<script setup lang="ts">
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.page-title {
  font-size: 32px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 24px;
}

.stat-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background: white;
  border-radius: 8px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: white;
}

.user-icon {
  background: linear-gradient(135deg, #667eea, #764ba2);
}

.flow-icon {
  background: linear-gradient(135deg, #f093fb, #f5576c);
}

.bug-icon {
  background: linear-gradient(135deg, #4facfe, #00f2fe);
}

.todo-icon {
  background: linear-gradient(135deg, #43e97b, #38f9d7);
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.welcome-card {
  background: white;
  border-radius: 8px;
  padding: 32px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.welcome-card h2 {
  color: #303133;
  margin-bottom: 12px;
}

.welcome-card p {
  color: #606266;
  line-height: 1.8;
}
</style>

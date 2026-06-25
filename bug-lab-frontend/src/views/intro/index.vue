<template>
  <div class="intro-page">
    <div class="intro-hero">
      <h1>BugLab 平台介绍</h1>
      <p class="subtitle">一站式流程管理与 Bug 追踪协作平台</p>
    </div>

    <div class="intro-section">
      <div class="section-header">
        <el-icon :size="24"><HomeFilled /></el-icon>
        <h2>平台概览</h2>
      </div>
      <p class="section-desc">
        BugLab 是一个面向团队协作的流程管理和缺陷追踪平台，旨在帮助团队规范化工作流程，
        实现从申请发起到逐级审批的全流程闭环管理，同时提供 Bug 集中管理能力，
        让团队协作更高效、更透明。
      </p>
    </div>

    <div class="intro-section">
      <div class="section-header">
        <el-icon :size="24"><Document /></el-icon>
        <h2>流程管理</h2>
      </div>
      <p class="section-desc">
        流程管理是平台的核心模块，支持自定义审批流程，覆盖从发起、分发、审核、复核到最终领导审批的完整链路。
      </p>
      <div class="feature-grid">
        <div class="feature-card">
          <div class="feature-icon"><el-icon :size="28"><Edit /></el-icon></div>
          <h3>流程配置</h3>
          <p>自定义搭建审批流程，灵活设置节点顺序、节点类型（分发/审核/复核/领导审批），支持配置表单字段和驳回目标。</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon"><el-icon :size="28"><VideoPlay /></el-icon></div>
          <h3>发起流程</h3>
          <p>选择已上线的流程模板，填写表单数据后一键发起。支持多种字段类型（文本、日期、文本域），满足不同场景需求。</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon"><el-icon :size="28"><Bell /></el-icon></div>
          <h3>我的待办</h3>
          <p>集中展示所有待处理的审批任务。审核员、复核员、领导、分发员可在此处理审批、驳回或进行分发操作。</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon"><el-icon :size="28"><Search /></el-icon></div>
          <h3>流程查询</h3>
          <p>按流程名称、状态筛选查询历史流程记录，查看每个流程的节点流转详情、审批意见及表单数据。</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon"><el-icon :size="28"><Monitor /></el-icon></div>
          <h3>流程监控</h3>
          <p>管理员可查看所有正在进行的流程，掌握全局进度。支持一键删除异常流程，确保系统运行健康。</p>
        </div>
      </div>
    </div>

    <div class="intro-section">
      <div class="section-header">
        <el-icon :size="24"><Warning /></el-icon>
        <h2>Bug 管理</h2>
      </div>
      <p class="section-desc">
        统一的缺陷管理入口，帮助团队记录、追踪和定位系统中的各类问题。
      </p>
      <div class="feature-grid">
        <div class="feature-card">
          <div class="feature-icon"><el-icon :size="28"><List /></el-icon></div>
          <h3>Bug 列表</h3>
          <p>集中管理所有缺陷，支持按类型（UI异常/数据异常/接口异常/流程异常）分类查看，可灵活启用或禁用。</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon"><el-icon :size="28"><Link /></el-icon></div>
          <h3>Bug 绑定</h3>
          <p>将 Bug 与平台页面、流程节点或 API 接口进行绑定，实现缺陷与功能点的精准关联，方便快速定位问题范围。</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon"><el-icon :size="28"><Timer /></el-icon></div>
          <h3>触发日志</h3>
          <p>自动记录 Bug 触发历史，包括触发用户、触发位置和触发时间，为问题排查提供完整的时间线依据。</p>
        </div>
      </div>
    </div>

    <div class="intro-section">
      <div class="section-header">
        <el-icon :size="24"><Setting /></el-icon>
        <h2>系统管理</h2>
      </div>
      <p class="section-desc">
        提供完善的用户与权限管理体系，支持多角色协作。
      </p>
      <div class="feature-grid">
        <div class="feature-card">
          <div class="feature-icon"><el-icon :size="28"><User /></el-icon></div>
          <h3>用户管理</h3>
          <p>管理平台用户账号，支持新增、编辑、启用/禁用，管理员可为用户分配不同角色。</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon"><el-icon :size="28"><Lock /></el-icon></div>
          <h3>角色权限</h3>
          <p>精细化的菜单权限控制。系统预置六大角色（发起人/审核员/复核员/领导/分发员/管理员），不同角色拥有不同的功能菜单。</p>
        </div>
      </div>
    </div>

    <div class="intro-section">
      <div class="section-header">
        <el-icon :size="24"><Avatar /></el-icon>
        <h2>角色体系</h2>
      </div>
      <p class="section-desc">
        平台内置六种角色，各司其职，形成完整的协作闭环：
      </p>
      <el-table :data="roles" border stripe style="width: 100%; max-width: 800px; margin: 0 auto;">
        <el-table-column prop="role" label="角色" width="120" />
        <el-table-column prop="desc" label="职责说明" />
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { HomeFilled, Document, Edit, VideoPlay, Bell, Search, Monitor, Warning, List, Link, Timer, Setting, User, Lock, Avatar } from '@element-plus/icons-vue'

const roles = [
  { role: '发起人', desc: '选择流程模板发起申请，填写表单数据，提交后进入审批流程。可随时查看自己的流程进度。' },
  { role: '分发员', desc: '在流程启动后将任务分发给指定的审核员和复核员，决定后续节点的具体处理人。' },
  { role: '审核员', desc: '对分发到自己的流程进行审核，填写审核意见，可选择通过或驳回。' },
  { role: '复核员', desc: '对审核通过的流程进行二次复核，确保审批质量，同样可填写意见和操作。' },
  { role: '领导', desc: '流程的最终审批节点，对经过审核和复核的流程进行终审，通过后流程完成。' },
  { role: '管理员', desc: '拥有全部权限，管理用户和角色，配置流程模板，监控所有流程运行状态。' },
]
</script>

<style scoped>
.intro-page {
  padding: 24px;
  max-width: 1100px;
  margin: 0 auto;
}

.intro-hero {
  text-align: center;
  padding: 40px 0 32px;
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  border-radius: 12px;
  color: #fff;
  margin-bottom: 32px;
}

.intro-hero h1 {
  font-size: 32px;
  margin: 0 0 12px;
  font-weight: 600;
}

.intro-hero .subtitle {
  font-size: 16px;
  opacity: 0.9;
  margin: 0;
}

.intro-section {
  margin-bottom: 36px;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #303133;
  margin-bottom: 12px;
  padding-bottom: 10px;
  border-bottom: 2px solid #409eff;
}

.section-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}

.section-desc {
  color: #606266;
  font-size: 15px;
  line-height: 1.8;
  margin: 0 0 20px;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
}

.feature-card {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 20px;
  transition: box-shadow 0.3s, transform 0.3s;
}

.feature-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  transform: translateY(-2px);
}

.feature-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  background: #ecf5ff;
  color: #409eff;
  margin-bottom: 12px;
}

.feature-card h3 {
  margin: 0 0 8px;
  font-size: 16px;
  color: #303133;
}

.feature-card p {
  margin: 0;
  font-size: 14px;
  color: #909399;
  line-height: 1.7;
}
</style>

---
name: BugLab平台实现计划
overview: 基于 Java 8 + Spring Boot + Vue 3 实现 Bug 模拟测试练习平台，包含用户管理、角色权限、流程管理（拖拽式配置）、Bug 自定义四大核心模块，提供完整的数据库初始化脚本。
design:
  architecture:
    framework: vue
  styleKeywords:
    - 简洁
    - 专业
    - 清晰
  fontSystem:
    fontFamily: PingFang SC
    heading:
      size: 32px
      weight: 600
    subheading:
      size: 18px
      weight: 500
    body:
      size: 14px
      weight: 400
  colorSystem:
    primary:
      - "#409EFF"
      - "#67C23A"
    background:
      - "#F5F7FA"
      - "#FFFFFF"
    text:
      - "#303133"
      - "#606266"
    functional:
      - "#67C23A"
      - "#F56C6C"
      - "#E6A23C"
todos:
  - id: init-project
    content: 创建项目基础结构（后端Spring Boot + 前端Vue 3脚手架）
    status: completed
  - id: db-init
    content: 创建MySQL数据库初始化脚本（14张表 + 预置角色、菜单、管理员账号初始数据）
    status: completed
  - id: backend-framework
    content: 实现后端基础框架（JWT认证、全局异常处理、MyBatis-Plus配置、跨域配置）
    status: completed
    dependencies:
      - init-project
      - db-init
  - id: user-role-module
    content: 实现用户管理和角色权限管理模块（用户CRUD、角色分配、菜单权限分配）
    status: completed
    dependencies:
      - backend-framework
  - id: flow-module
    content: 实现流程管理模块（流程定义、拖拽式节点配置后端API、流程实例发起和审批流转）
    status: completed
    dependencies:
      - backend-framework
  - id: distribution-module
    content: 实现分发员功能模块（从审核员列表选择用户分配流程）
    status: completed
    dependencies:
      - flow-module
  - id: bug-module
    content: 实现Bug管理模块（Bug CRUD、启用禁用、页面/节点绑定、前后端Bug触发机制）
    status: completed
    dependencies:
      - backend-framework
  - id: frontend-pages
    content: 实现前端页面（登录、用户管理、角色权限、流程管理、Bug管理、拖拽式流程设计器）
    status: completed
    dependencies:
      - user-role-module
      - flow-module
      - bug-module
  - id: integration-test
    content: 前后端联调测试，修复问题，完善文档
    status: completed
    dependencies:
      - frontend-pages
---

## 产品概述

BugLab 是一个 Bug 模拟测试练习平台，以审批流程为核心业务场景。平台支持管理员自定义植入 Bug，供测试人员进行缺陷发现练习。系统采用 Java 后端 + Vue 前端实现完整前后端分离架构。

## 核心功能

### 1. 用户管理模块

- 用户列表展示（姓名、角色列表、账号状态）
- 支持按姓名模糊搜索，按角色、状态筛选
- 新增用户（姓名、初始密码）、删除用户、重置密码
- 为单个用户分配/取消多个角色（用户与角色为一对多关系）

### 2. 角色与权限管理模块

- 预置 6 种固定角色：管理员、审核员、复核员、领导、发起人、分发员
- 为角色分配前端页面菜单权限，未授权角色无法看到对应菜单

### 3. 流程管理模块

#### 3.1 流程配置（管理员操作）

- 新建流程：设置流程名称、配置基础表单字段（文本、日期、多行文本）
- 拖拽式节点配置：按顺序添加审批节点，每个节点绑定一个对应审批角色
- 流转规则：
- 发起节点：发起人发起流程
- 分发节点：分发员为流程分配审核员
- 审批节点：审核员审核通过进入下一节点，驳回则退回发起节点
- 复核节点：复核员复核通过进入下一节点，驳回则退回上一节点
- 领导节点：领导审批通过则办结，驳回则退回上一节点
- 流程删除：在流程列表可删除流程

#### 3.2 流程审批（业务操作）

- 发起流程：展示所有已上线流程，填写表单后提交，自动流转至下个节点
- 待办：展示当前登录角色的待处理流程，点击进入详情处理
- 流程查询：支持查看「我发起的」「我经办的」流程，可查看完整审批记录与当前状态
- 若处于当前用户待处理状态则显示处理按钮，否则显示查看按钮

### 4. Bug 自定义模块

- Bug 信息管理：新增、编辑、删除 Bug，填写 Bug 名称、缺陷类型、触发位置、表现效果
- Bug 植入绑定：将 Bug 绑定到界面或流程节点
- 一键开关：Bug 支持启用/禁用，启用后对应位置出现缺陷效果（前端视觉缺陷 + 后端数据/接口异常）

### 5. 分发员功能

- 分发员从审核员列表中选择指定用户，为流程相关角色分配用户

## 技术栈选择

### 后端技术栈

- Java 8 + Spring Boot 2.7.x
- MyBatis-Plus 3.5.x
- MySQL 8.0.35
- JWT 认证
- Spring AOP（用于 Bug 触发拦截）

### 前端技术栈

- Vue 3 + TypeScript
- Element Plus UI 组件库
- Pinia 状态管理
- Vue Router 4 路由权限控制
- Vite 构建工具
- VueFlow（拖拽式流程节点配置）

## 实现方案

### 系统架构

系统采用前后端分离架构：

- 前端通过 Axios 调用后端 REST API
- JWT Token 用于用户认证和权限校验
- 后端采用经典三层架构：Controller → Service → Mapper

### 数据库设计（14张核心表）

1. **sys_user** - 用户表
2. **sys_role** - 角色表（预置6种角色）
3. **sys_user_role** - 用户角色关联表
4. **sys_menu** - 菜单表
5. **sys_role_menu** - 角色菜单关联表
6. **flow_definition** - 流程定义表
7. **flow_form_field** - 流程表单字段表
8. **flow_node** - 流程节点表
9. **flow_instance** - 流程实例表
10. **flow_approval_record** - 审批记录表
11. **flow_distribution** - 分发配置表
12. **bug_info** - Bug信息表
13. **bug_binding** - Bug绑定表
14. **bug_trigger_log** - Bug触发日志表

### 后端模块划分

```
bug-lab-backend/
├── src/main/java/com/buglab/
│   ├── controller/       # 控制器层
│   │   ├── sys/          # 系统管理（用户、角色、菜单）
│   │   ├── flow/         # 流程管理
│   │   └── bug/          # Bug管理
│   ├── service/          # 业务逻辑层
│   │   └── impl/
│   ├── mapper/           # 数据访问层
│   ├── entity/           # 实体类
│   ├── dto/              # 数据传输对象
│   ├── vo/               # 视图对象
│   ├── config/           # 配置类（JWT、MyBatis-Plus、跨域）
│   ├── interceptor/      # 拦截器（权限校验）
│   ├── aspect/           # AOP切面（Bug触发）
│   └── utils/            # 工具类
```

### 前端模块划分

```
bug-lab-frontend/
├── src/
│   ├── views/            # 页面视图
│   │   ├── user/         # 用户管理
│   │   ├── role/         # 角色权限管理
│   │   ├── flow/         # 流程管理
│   │   └── bug/          # Bug管理
│   ├── components/       # 公共组件
│   │   └── FlowDesigner/# 拖拽式流程设计器
│   ├── store/            # Pinia状态管理
│   ├── router/           # 路由配置
│   ├── api/              # 接口封装
│   └── utils/            # 工具函数
```

### 关键实现细节

#### 1. 拖拽式流程节点配置

- 使用 VueFlow 实现拖拽式节点配置
- 节点类型：start（发起）、distribute（分发）、approve（审批）、review（复核）、leader（领导）、end（结束）
- 支持节点连线配置流转规则

#### 2. Bug 触发实现

- 前端：根据 Bug 绑定配置，在对应页面/节点渲染缺陷效果（如按钮消失、数据错乱等）
- 后端：通过 AOP 拦截指定接口，模拟数据异常/接口异常
- Bug 启用时：前端显示视觉缺陷，后端可返回异常数据

#### 3. 分发员功能

- 分发员登录后，对待分发的流程实例选择审核员
- 从具有"审核员"角色的用户列表中选取指定用户
- 分发后流程流转到指定的审核员待办

#### 4. 权限控制

- JWT 认证 + 自定义注解权限校验
- 前端路由守卫 + 动态菜单渲染
- 后端接口级权限拦截

## 目录结构

```
BugLab/
├── bug-lab-backend/                    # [NEW] Spring Boot 后端项目
│   ├── src/main/java/com/buglab/
│   │   ├── BugLabApplication.java     # 启动类
│   │   ├── controller/
│   │   │   ├── sys/
│   │   │   │   ├── UserController.java
│   │   │   │   ├── RoleController.java
│   │   │   │   └── MenuController.java
│   │   │   ├── flow/
│   │   │   │   ├── FlowDefinitionController.java
│   │   │   │   ├── FlowInstanceController.java
│   │   │   │   └── FlowDistributionController.java
│   │   │   └── bug/
│   │   │       └── BugController.java
│   │   ├── service/
│   │   ├── mapper/
│   │   ├── entity/
│   │   ├── dto/
│   │   ├── vo/
│   │   ├── config/
│   │   ├── interceptor/
│   │   ├── aspect/
│   │   └── utils/
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── mapper/
│   └── pom.xml
│
├── bug-lab-frontend/                   # [NEW] Vue 3 前端项目
│   ├── src/
│   │   ├── views/
│   │   ├── components/
│   │   │   └── FlowDesigner/
│   │   ├── store/
│   │   ├── router/
│   │   ├── api/
│   │   └── utils/
│   ├── package.json
│   └── vite.config.ts
│
└── sql/                                # [NEW] 数据库脚本
    └── init.sql                        # 数据库初始化脚本（含表结构和初始数据）
```

## 设计风格

采用现代简洁的企业级后台管理系统设计风格，基于 Element Plus 组件库实现。整体风格清晰、专业，适合测试练习平台的使用场景。

## 页面规划（6个核心页面）

### 1. 登录页面

- 顶部：系统 Logo + "BugLab 测试练习平台" 标题
- 中间：登录表单（用户名、密码、登录按钮）
- 底部：版权信息

### 2. 首页/仪表盘

- 顶部：顶部导航栏（系统名称、用户信息、退出按钮）
- 左侧：侧边栏菜单（根据角色动态渲染）
- 主内容区：统计卡片（用户数、流程数、Bug数、待办数）

### 3. 用户管理页面

- 顶部：搜索栏（姓名模糊搜索、角色筛选、状态筛选）
- 中间：用户列表表格（姓名、角色列表、账号状态、操作按钮）
- 底部：分页组件
- 操作：新增用户弹窗、角色分配弹窗、重置密码确认框

### 4. 流程管理页面（含流程设计器）

- 顶部：流程列表表格（流程名称、状态、创建人、操作按钮）
- 流程配置：拖拽式流程设计器（VueFlow）
- 左侧：节点类型面板（可拖拽）
- 中间：画布区域（节点连线配置）
- 右侧：节点属性配置面板
- 流程审批：待办列表、发起流程、流程查询

### 5. 角色权限管理页面

- 左侧：角色列表（预置6种角色）
- 右侧：菜单权限树形选择器
- 支持为角色分配/取消菜单权限

### 6. Bug管理页面

- 顶部：Bug列表表格（Bug名称、缺陷类型、触发位置、状态）
- 操作：新增/编辑Bug弹窗、启用/禁用开关、绑定位置配置
- Bug绑定：选择触发位置（页面或流程节点）
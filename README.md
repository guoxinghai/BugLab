# BugLab - Bug 模拟测试练习平台

## 项目简介

BugLab 是一个 Bug 模拟测试练习平台，以审批流程为核心业务场景。平台支持管理员自定义植入 Bug，供测试人员进行缺陷发现练习。

## 技术栈

### 后端
- Java 8
- Spring Boot 2.7.18
- MyBatis-Plus 3.5.5
- MySQL 8.0.35
- JWT 认证
- Spring AOP（Bug 触发）

### 前端
- Vue 3 + TypeScript
- Element Plus UI
- Pinia 状态管理
- Vue Router 4
- Vite 5
- Tailwind CSS

## 项目结构

```
BugLab/
├── bug-lab-backend/    # Spring Boot 后端
├── bug-lab-frontend/   # Vue 3 前端
├── sql/               # 数据库脚本
│   └── init.sql       # 数据库初始化脚本
└── README.md
```

## 快速开始

### 1. 数据库初始化

```bash
# 登录 MySQL
mysql -u root -p

# 执行初始化脚本
source sql/init.sql
```

初始管理员账号：
- 用户名：admin
- 密码：123456

### 2. 后端启动

```bash
cd bug-lab-backend
mvn clean install
mvn spring-boot:run
```

后端启动在 `http://localhost:8080`

### 3. 前端启动

```bash
cd bug-lab-frontend
npm install
npm run dev
```

前端启动在 `http://localhost:3000`

### 4. 访问系统

打开浏览器访问 `http://localhost:3000`，使用 admin/123456 登录。

## 功能模块

### 1. 用户管理
- 用户列表展示（支持搜索、筛选）
- 新增/编辑/删除用户
- 重置密码
- 分配角色

### 2. 角色权限管理
- 预置 6 种角色（管理员、审核员、复核员、领导、发起人、分发员）
- 菜单权限分配

### 3. 流程管理
- 流程配置（新建流程、配置表单字段、节点配置）
- 流程上线/下线
- 发起流程
- 待办处理
- 流程查询

### 4. Bug 管理
- Bug 信息管理
- Bug 启用/禁用
- Bug 绑定位置（页面、流程节点、API）
- Bug 触发效果配置

## 预置角色说明

| 角色 | 权限说明 |
|------|----------|
| 管理员 | 全部功能权限 |
| 分发员 | 为流程分配审核员 |
| 审核员 | 对应节点审批、查看待办/已办 |
| 复核员 | 对应节点复核、查看待办/已办 |
| 领导 | 对应节点终审、查看全量流程 |
| 发起人 | 发起流程 |

## 注意事项

1. 后端配置文件 `application.yml` 中的数据库连接信息需要根据实际情况修改
2. 前端 `.env.development` 配置后端代理地址
3. JWT Token 有效期默认 24 小时
4. 已上线的流程不能修改

## 开发说明

### 后端开发
- 使用 MyBatis-Plus 简化数据库操作
- JWT 拦截器验证 Token
- 全局异常处理统一返回格式

### 前端开发
- 使用 Pinia 管理用户状态
- Axios 拦截器自动附加 Token
- 路由守卫控制页面访问权限

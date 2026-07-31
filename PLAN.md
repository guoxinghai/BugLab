# BugLab 开发计划 / 待办

> 本文件用于跨会话（重启）保留"将要做的事情"。每次启动后优先查看这里的待修复项。
> 项目背景与核心缺口见 `memory/project_buglab.md`。

---

## 🔴 待修复（下次启动处理）

_（无，见下方已完成）_

---

## ✅ 已完成（本次会话）

### [BUG] 流程配置：字段设置"长度上限/必填"后点保存报错 —— 已修复

- **根因**：运行中的 `buglab.flow_form_field` 表缺少 `max_length` / `required` 两列（已有库未执行增量迁移），MyBatis-Plus 的 insert 带上这两列 → `Unknown column` → 500。
- **已执行修复**：对已有数据库执行 `sql/migration_add_field_config.sql` 迁移，两列已成功加上（`max_length INT NULL`、`required TINYINT DEFAULT 0`）。
- **验证**：`DESCRIBE flow_form_field` 确认两列存在；并用一次性探针 INSERT（`max_length=10, required=1`）成功、随后清理，复现了此前 500 的 SQL 路径，证明根因已消除。
- **用户侧验收**：启动后端后，打开「流程配置」→ 编辑某流程 → 添加一个文本字段，填"长度上限=10"、勾"必填" → 保存应成功；发起该流程时该字段应显示必填 `*` 且超出 10 字被拦截。
- **备注**：本次为纯表结构增量变更，无需改代码，后端热加载/重启均可。
- **状态**：✅ 迁移已执行并验证；待用户在 UI 走查（后端当前未运行，需用户启动）。
- **记录时间**：2026-07-28

### [FEAT] 分发员节点可查看流程字段（只读）

- **需求**：分发（分发员）节点原本只能分配审核员/复核员，看不到发起时填写的表单字段；现要求可见且只读。
- **改动**：`bug-lab-frontend/src/views/flow/todo.vue`
  - `showHandleDialog` 已 `getFlowDetail` 取到 `res.data`，将其传给 `showDistributeDialog(row, res.data)`（避免重复请求）。
  - `showDistributeDialog` 解析 `detailData.fields` 与 `instance.formData`，存入 `distDialog.fields` / `distDialog.formData`。
  - `distDialog` 模板在提示框后、审核员/复核员面板前，用 `el-descriptions`（与详情弹窗一致的只读样式）展示字段值。
- **验证**：`vue-tsc --noEmit` 零报错。待用户在 UI 走查（打开待办 → 分发节点弹窗应显示"表单数据"只读区）。
- **记录时间**：2026-07-28

---

## ✅ 已完成（本批会话）

- 流程表单字段支持「长度上限」与「是否必填」配置（后端实体/SQL、前端配置 UI）。
- 流程发起与补正（发起节点）校验：必填项非空、文本/多行文本不超长度上限（前端+后端双校验）。
- 其他审批节点字段只读；审批意见/分发备注增加 100 字上限（前端 `maxlength` + 后端拦截）。
- 修复 `user/index.vue` 的 TS 类型错误（`vue-tsc` 已零报错）。

---

## 📌 备注 / 约定

- 数据库脚本分两类：`sql/init.sql` 仅用于全新初始化；**已有库必须用 `sql/migration_add_*.sql` 增量迁移**，切勿对已有库重跑 init。
- 任何给实体新增非空语义字段的改动，都必须同步提供迁移脚本，否则已有库会 500。

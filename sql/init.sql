-- =====================================================
-- BugLab 数据库初始化脚本
-- MySQL 8.0.35
-- =====================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `buglab` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE `buglab`;

-- =====================================================
-- 1. 用户表
-- =====================================================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- =====================================================
-- 2. 角色表
-- =====================================================
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `role_key` VARCHAR(50) NOT NULL COMMENT '角色标识',
    `role_type` TINYINT DEFAULT 0 COMMENT '类型：0-普通角色 1-预置角色',
    `remark` VARCHAR(200) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_key` (`role_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- =====================================================
-- 3. 用户角色关联表
-- =====================================================
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`user_id`, `role_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- =====================================================
-- 4. 菜单表
-- =====================================================
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
    `menu_name` VARCHAR(50) NOT NULL COMMENT '菜单名称',
    `menu_path` VARCHAR(100) DEFAULT NULL COMMENT '路由路径',
    `menu_component` VARCHAR(100) DEFAULT NULL COMMENT '组件路径',
    `menu_icon` VARCHAR(50) DEFAULT NULL COMMENT '菜单图标',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父菜单ID',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `hidden` TINYINT DEFAULT 0 COMMENT '是否隐藏：0-显示 1-隐藏',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- =====================================================
-- 5. 角色菜单关联表
-- =====================================================
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `menu_id` BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (`role_id`, `menu_id`),
    KEY `idx_menu_id` (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- =====================================================
-- 6. 流程定义表
-- =====================================================
DROP TABLE IF EXISTS `flow_definition`;
CREATE TABLE `flow_definition` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '流程ID',
    `flow_name` VARCHAR(100) NOT NULL COMMENT '流程名称',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0-草稿 1-上线',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流程定义表';

-- =====================================================
-- 7. 流程表单字段表
-- =====================================================
DROP TABLE IF EXISTS `flow_form_field`;
CREATE TABLE `flow_form_field` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '字段ID',
    `flow_id` BIGINT NOT NULL COMMENT '流程ID',
    `field_name` VARCHAR(50) NOT NULL COMMENT '字段名称',
    `field_type` VARCHAR(20) NOT NULL COMMENT '字段类型：text/date/textarea',
    `max_length` INT DEFAULT NULL COMMENT '长度上限（文本/多行文本），NULL或0表示不限制',
    `required` TINYINT DEFAULT 0 COMMENT '是否必填：0-非必填 1-必填',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_flow_id` (`flow_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流程表单字段表';

-- =====================================================
-- 8. 流程节点表
-- =====================================================
DROP TABLE IF EXISTS `flow_node`;
CREATE TABLE `flow_node` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '节点ID',
    `flow_id` BIGINT NOT NULL COMMENT '流程ID',
    `node_name` VARCHAR(50) NOT NULL COMMENT '节点名称',
    `node_type` VARCHAR(20) NOT NULL COMMENT '节点类型：start/distribute/audit/review/leader/end',
    `role_id` BIGINT DEFAULT NULL COMMENT '绑定的角色ID',
    `node_order` INT NOT NULL COMMENT '节点顺序',
    `reject_target` INT DEFAULT NULL COMMENT '驳回目标节点顺序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_flow_id` (`flow_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流程节点表';

-- =====================================================
-- 9. 流程实例表
-- =====================================================
DROP TABLE IF EXISTS `flow_instance`;
CREATE TABLE `flow_instance` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '实例ID',
    `flow_id` BIGINT NOT NULL COMMENT '流程ID',
    `flow_name` VARCHAR(100) DEFAULT NULL COMMENT '流程名称',
    `form_data` JSON DEFAULT NULL COMMENT '表单数据',
    `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending/processing/approved/rejected',
    `current_node_id` BIGINT DEFAULT NULL COMMENT '当前节点ID',
    `start_user_id` BIGINT DEFAULT NULL COMMENT '发起人ID',
    `start_user_name` VARCHAR(50) DEFAULT NULL COMMENT '发起人姓名',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_flow_id` (`flow_id`),
    KEY `idx_start_user_id` (`start_user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流程实例表';

-- =====================================================
-- 10. 流程审批记录表
-- =====================================================
DROP TABLE IF EXISTS `flow_approval_record`;
CREATE TABLE `flow_approval_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `instance_id` BIGINT NOT NULL COMMENT '流程实例ID',
    `node_id` BIGINT DEFAULT NULL COMMENT '节点ID',
    `node_name` VARCHAR(50) DEFAULT NULL COMMENT '节点名称',
    `handler_id` BIGINT DEFAULT NULL COMMENT '处理人ID',
    `handler_name` VARCHAR(50) DEFAULT NULL COMMENT '处理人姓名',
    `action` VARCHAR(20) DEFAULT NULL COMMENT '操作：approve/reject/start',
    `comment` TEXT DEFAULT NULL COMMENT '处理意见',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_instance_id` (`instance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流程审批记录表';

-- =====================================================
-- 11. 分发配置表（修改为通用 roleId+userId 结构）
-- =====================================================
DROP TABLE IF EXISTS `flow_distribution`;
CREATE TABLE `flow_distribution` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `instance_id` BIGINT NOT NULL COMMENT '流程实例ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID：2-审核员 3-复核员',
    `user_id` BIGINT NOT NULL COMMENT '被分配的用户ID',
    `user_name` VARCHAR(50) DEFAULT NULL COMMENT '用户名',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_instance_id` (`instance_id`),
    KEY `idx_instance_role` (`instance_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分发配置表';

-- =====================================================
-- 12. Bug信息表
-- =====================================================
DROP TABLE IF EXISTS `bug_info`;
CREATE TABLE `bug_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Bug ID',
    `bug_name` VARCHAR(100) NOT NULL COMMENT 'Bug名称',
    `bug_type` VARCHAR(50) NOT NULL COMMENT '缺陷类型：UI异常/数据异常/接口异常/流程异常',
    `trigger_location` VARCHAR(200) DEFAULT NULL COMMENT '触发位置描述',
    `effect_description` TEXT DEFAULT NULL COMMENT '表现效果描述',
    `effect_config` JSON DEFAULT NULL COMMENT '效果配置',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0-禁用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Bug信息表';

-- =====================================================
-- 13. Bug绑定表
-- =====================================================
DROP TABLE IF EXISTS `bug_binding`;
CREATE TABLE `bug_binding` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `bug_id` BIGINT NOT NULL COMMENT 'Bug ID',
    `target_type` VARCHAR(50) NOT NULL COMMENT '目标类型：page/flow_node/api',
    `target_id` VARCHAR(100) DEFAULT NULL COMMENT '目标ID（页面路径或节点ID或API路径）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_bug_id` (`bug_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Bug绑定表';

-- =====================================================
-- 14. Bug触发日志表
-- =====================================================
DROP TABLE IF EXISTS `bug_trigger_log`;
CREATE TABLE `bug_trigger_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `bug_id` BIGINT DEFAULT NULL COMMENT 'Bug ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '触发用户ID',
    `trigger_location` VARCHAR(200) DEFAULT NULL COMMENT '触发位置',
    `trigger_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '触发时间',
    PRIMARY KEY (`id`),
    KEY `idx_bug_id` (`bug_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Bug触发日志表';

-- =====================================================
-- 插入初始数据
-- =====================================================

-- 预置角色（6种）
INSERT INTO `sys_role` (`id`, `role_name`, `role_key`, `role_type`, `remark`) VALUES
(1, '管理员', 'admin', 1, '系统管理员，拥有全部权限'),
(2, '审核员', 'auditor', 1, '流程审核员'),
(3, '复核员', 'reviewer', 1, '流程复核员'),
(4, '领导', 'leader', 1, '流程领导审批'),
(5, '发起人', 'initiator', 1, '流程发起人'),
(6, '分发员', 'distributor', 1, '流程分发员');

-- 初始用户（密码均为 123456，BCrypt加密）
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `status`) VALUES
(1, 'admin', '$2a$10$hLStMf97MfFf9tVeMB8.Ju3ot2Ts7We4KGvP2rJx9qXgl/X38TS2q', '系统管理员', 1),
(2, 'tjr001', '$2a$10$hLStMf97MfFf9tVeMB8.Ju3ot2Ts7We4KGvP2rJx9qXgl/X38TS2q', '发起人01', 1),
(3, 'tjr002', '$2a$10$hLStMf97MfFf9tVeMB8.Ju3ot2Ts7We4KGvP2rJx9qXgl/X38TS2q', '发起人02', 1),
(4, 'shy001', '$2a$10$hLStMf97MfFf9tVeMB8.Ju3ot2Ts7We4KGvP2rJx9qXgl/X38TS2q', '审核员01', 1),
(5, 'shy002', '$2a$10$hLStMf97MfFf9tVeMB8.Ju3ot2Ts7We4KGvP2rJx9qXgl/X38TS2q', '审核员02', 1),
(6, 'fhy001', '$2a$10$hLStMf97MfFf9tVeMB8.Ju3ot2Ts7We4KGvP2rJx9qXgl/X38TS2q', '复核员01', 1),
(7, 'fhy002', '$2a$10$hLStMf97MfFf9tVeMB8.Ju3ot2Ts7We4KGvP2rJx9qXgl/X38TS2q', '复核员02', 1),
(8, 'ld001', '$2a$10$hLStMf97MfFf9tVeMB8.Ju3ot2Ts7We4KGvP2rJx9qXgl/X38TS2q', '领导01', 1),
(9, 'ld002', '$2a$10$hLStMf97MfFf9tVeMB8.Ju3ot2Ts7We4KGvP2rJx9qXgl/X38TS2q', '领导02', 1),
(10, 'ffy001', '$2a$10$hLStMf97MfFf9tVeMB8.Ju3ot2Ts7We4KGvP2rJx9qXgl/X38TS2q', '分发员01', 1),
(11, 'ffy002', '$2a$10$hLStMf97MfFf9tVeMB8.Ju3ot2Ts7We4KGvP2rJx9qXgl/X38TS2q', '分发员02', 1);

-- 用户角色关联
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1),
-- 发起人 (role_id=5)
(2, 5), (3, 5),
-- 审核员 (role_id=2)
(4, 2), (5, 2),
-- 复核员 (role_id=3)
(6, 3), (7, 3),
-- 领导 (role_id=4)
(8, 4), (9, 4),
-- 分发员 (role_id=6)
(10, 6), (11, 6);

-- 菜单数据
INSERT INTO `sys_menu` (`id`, `menu_name`, `menu_path`, `menu_component`, `menu_icon`, `parent_id`, `sort`) VALUES
(1, '系统管理', 'system', 'Layout', 'Setting', 0, 1),
(2, '用户管理', 'user', 'system/user/index', 'User', 1, 1),
(3, '角色权限', 'role', 'system/role/index', 'Lock', 1, 2),
(4, '流程管理', 'flow', 'Layout', 'Document', 0, 2),
(5, '流程配置', 'definition', 'flow/definition/index', 'Edit', 4, 1),
(6, '发起流程', 'start', 'flow/start/index', 'VideoPlay', 4, 2),
(7, '我的待办', 'todo', 'flow/todo/index', 'Bell', 4, 3),
(8, '流程查询', 'query', 'flow/query/index', 'Search', 4, 4),
(9, 'Bug管理', 'bug', 'Layout', 'Warning', 0, 3),
(10, 'Bug列表', 'list', 'bug/list/index', 'List', 9, 1),
(11, '首页', 'dashboard', 'dashboard/index', 'HomeFilled', 0, 0),
(12, '流程监控', 'admin', 'flow/admin/index', 'Monitor', 4, 5),
(13, '平台介绍', 'intro', 'intro/index', 'InfoFilled', 0, 4);

-- 角色菜单权限
-- 管理员：全部菜单
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10), (1, 11), (1, 12), (1, 13);

-- 发起人：首页 + 流程管理(发起流程、我的待办、流程查询) + 平台介绍
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(5, 11), (5, 4), (5, 6), (5, 7), (5, 8), (5, 13);

-- 审核员：首页 + 流程管理(我的待办、流程查询) + 平台介绍
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(2, 11), (2, 4), (2, 7), (2, 8), (2, 13);

-- 复核员：首页 + 流程管理(我的待办、流程查询) + 平台介绍
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(3, 11), (3, 4), (3, 7), (3, 8), (3, 13);

-- 领导：首页 + 流程管理(我的待办、流程查询) + 平台介绍
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(4, 11), (4, 4), (4, 7), (4, 8), (4, 13);

-- 分发员：首页 + 流程管理(我的待办、流程查询) + 平台介绍
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(6, 11), (6, 4), (6, 7), (6, 8), (6, 13);

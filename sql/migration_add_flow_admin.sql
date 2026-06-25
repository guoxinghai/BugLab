-- 为已有数据库添加"流程监控"菜单（admin 专用）
-- 如果使用 init.sql 全新初始化则无需执行此脚本

-- 插入菜单
INSERT IGNORE INTO `sys_menu` (`id`, `menu_name`, `menu_path`, `menu_component`, `menu_icon`, `parent_id`, `sort`) VALUES
(12, '流程监控', 'admin', 'flow/admin/index', 'Monitor', 4, 5);

-- 为管理员角色(role_id=1)分配菜单权限
INSERT IGNORE INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (1, 12);

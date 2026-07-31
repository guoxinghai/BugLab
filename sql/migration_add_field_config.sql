-- 为已存在的数据库补充"表单字段长度上限 / 是否必填"配置列
-- 如果使用 init.sql 全新初始化则无需执行此脚本

ALTER TABLE `flow_form_field`
    ADD COLUMN `max_length` INT DEFAULT NULL COMMENT '长度上限（文本/多行文本），NULL或0表示不限制'
        AFTER `field_type`,
    ADD COLUMN `required` TINYINT DEFAULT 0 COMMENT '是否必填：0-非必填 1-必填'
        AFTER `max_length`;

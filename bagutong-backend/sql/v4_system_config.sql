-- 系统配置表
-- 用于存储全局配置，限制用户行为或开启系统功能

use bagutong;

-- 系统配置表
create table if not exists system_config
(
    id          bigint auto_increment comment 'id' primary key,
    config_key  varchar(128)                        not null comment '配置键（唯一）',
    config_value varchar(1024)                      not null comment '配置值',
    config_type varchar(32) default 'STRING'        not null comment '配置类型（STRING/NUMBER/BOOLEAN/JSON）',
    description varchar(512)                        null comment '配置描述',
    status      tinyint     default 1               not null comment '状态（0-禁用 1-启用）',
    create_time datetime    default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    is_delete   tinyint     default 0               not null comment '是否删除',
    unique key uk_config_key (config_key)
) comment '系统配置表' collate = utf8mb4_unicode_ci;

-- 初始化一些常用配置
INSERT INTO system_config (config_key, config_value, config_type, description, status) VALUES
('user_register_enabled', 'true', 'BOOLEAN', '是否允许用户注册', 1),
('daily_question_limit', '100', 'NUMBER', '用户每日可查看题目数量限制', 1),
('ai_feature_enabled', 'true', 'BOOLEAN', '是否开启AI功能', 1),
('site_notice', '', 'STRING', '网站公告内容', 1),
('max_upload_size', '10485760', 'NUMBER', '最大上传文件大小（字节）', 1);

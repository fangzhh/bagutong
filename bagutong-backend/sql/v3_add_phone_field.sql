-- 用户表添加手机号字段
-- @author RobustH

use bagutong;

-- 添加手机号字段
ALTER TABLE user ADD COLUMN phone varchar(20) NULL COMMENT '手机号' AFTER mp_open_id;

-- 添加手机号索引（用于快速查询）
ALTER TABLE user ADD INDEX idx_phone (phone);

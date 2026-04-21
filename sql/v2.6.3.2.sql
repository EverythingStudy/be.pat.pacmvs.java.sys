-- 添加密码最后修改时间字段
ALTER TABLE sys_user
    ADD COLUMN pwd_update_date DATETIME NULL DEFAULT CURRENT_TIMESTAMP COMMENT '密码最后修改时间';

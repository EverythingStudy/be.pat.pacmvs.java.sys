-- 添加密码最后修改时间字段
ALTER TABLE sys_user
    ADD COLUMN pwd_update_date DATETIME NULL DEFAULT CURRENT_TIMESTAMP COMMENT '密码最后修改时间';
-- 添加账户锁定相关字段
ALTER TABLE sys_user
    ADD COLUMN lock_reason VARCHAR(100) NULL COMMENT '锁定原因代码（如：PASSWORD_RETRY_EXCEEDED）',
    ADD COLUMN lock_time   DATETIME     NULL COMMENT '锁定时间',
    ADD COLUMN pwd_error_count     INT DEFAULT 0 NULL COMMENT '密码连续错误次数',
    ADD COLUMN last_pwd_error_time DATETIME      NULL COMMENT '最后一次密码错误时间';



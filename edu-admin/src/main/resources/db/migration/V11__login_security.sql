-- ============================================
-- V11: 登录安全加固
-- 1) 连续登录失败计数与账号锁定
-- 2) Token 版本号：递增后已签发的旧 token 立即失效
-- ============================================

ALTER TABLE sys_user
    ADD COLUMN login_fail_count INT NOT NULL DEFAULT 0 COMMENT '连续登录失败次数' AFTER status,
    ADD COLUMN lock_until DATETIME NULL COMMENT '账号锁定截止时间' AFTER login_fail_count,
    ADD COLUMN token_version INT NOT NULL DEFAULT 0 COMMENT 'Token 版本，递增后旧 token 失效' AFTER lock_until;
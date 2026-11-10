-- ============================================
-- V6: 回填历史空时间字段
-- 说明：早期实体配置了 fill 但缺少 MetaObjectHandler，
--       导致部分插入记录的 create_time/update_time/enroll_time 为 NULL
-- 可重复执行：是（只更新 NULL 行）
-- 回滚：无需回滚（仅补全时间，不改变业务数据）
-- ============================================

UPDATE sys_user
SET create_time = COALESCE(create_time, update_time, NOW()),
    update_time = COALESCE(update_time, create_time, NOW())
WHERE create_time IS NULL OR update_time IS NULL;

UPDATE course_enrollment
SET enroll_time = COALESCE(enroll_time, update_time, NOW()),
    update_time = COALESCE(update_time, enroll_time, NOW())
WHERE enroll_time IS NULL OR update_time IS NULL;

UPDATE course_favorite
SET create_time = COALESCE(create_time, NOW())
WHERE create_time IS NULL;

UPDATE course_review
SET create_time = COALESCE(create_time, update_time, NOW()),
    update_time = COALESCE(update_time, create_time, NOW())
WHERE create_time IS NULL OR update_time IS NULL;

UPDATE learning_progress
SET create_time = COALESCE(create_time, update_time, NOW()),
    update_time = COALESCE(update_time, create_time, NOW())
WHERE create_time IS NULL OR update_time IS NULL;
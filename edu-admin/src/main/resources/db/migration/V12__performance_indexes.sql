-- ============================================
-- V12: 高频查询复合索引
-- 说明：课程列表、教师课程、课程评价、报名趋势
-- 复用说明：本脚本只执行一次，若手工重复执行需先删除同名索引
-- ============================================

-- 课程中心：status = 1 ORDER BY create_time DESC
ALTER TABLE course_info
    ADD INDEX idx_status_create (status, create_time);

-- 教师课程列表：teacher_id = ? ORDER BY update_time DESC
ALTER TABLE course_info
    ADD INDEX idx_teacher_update (teacher_id, update_time);

-- 课程评价列表：course_id = ? ORDER BY create_time DESC
ALTER TABLE course_review
    ADD INDEX idx_course_create (course_id, create_time);

-- 报名趋势：course_id IN (...) AND enroll_time >= ?
ALTER TABLE course_enrollment
    ADD INDEX idx_course_enroll (course_id, enroll_time);

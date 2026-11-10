-- ============================================
-- V5: 课程收藏与评价
-- 说明：新增收藏表、评价表，并为课程增加评价数字段
-- 可重复执行：否（ALTER TABLE 只执行一次）
-- 回滚：
--   ALTER TABLE course_info DROP COLUMN rating_count;
--   DROP TABLE IF EXISTS course_review;
--   DROP TABLE IF EXISTS course_favorite;
-- ============================================

CREATE TABLE IF NOT EXISTS course_favorite (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT NOT NULL COMMENT '用户ID',
    course_id   BIGINT NOT NULL COMMENT '课程ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_course (user_id, course_id),
    INDEX idx_user (user_id),
    INDEX idx_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程收藏表';

CREATE TABLE IF NOT EXISTS course_review (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT NOT NULL COMMENT '用户ID',
    course_id   BIGINT NOT NULL COMMENT '课程ID',
    rating      TINYINT NOT NULL COMMENT '评分 1-5',
    content     VARCHAR(1000) COMMENT '评价内容',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_course (user_id, course_id),
    INDEX idx_course (course_id),
    INDEX idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程评价表';

ALTER TABLE course_info
    ADD COLUMN rating_count INT DEFAULT 0 COMMENT '评价数' AFTER rating;
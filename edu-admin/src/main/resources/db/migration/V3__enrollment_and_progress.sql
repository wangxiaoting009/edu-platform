-- ============================================
-- V3: 选课报名与学习进度
-- 影响：course_enrollment、learning_progress
-- 可重复执行：是（CREATE TABLE IF NOT EXISTS）
-- ============================================

CREATE TABLE IF NOT EXISTS course_enrollment (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL COMMENT '用户ID',
    course_id       BIGINT NOT NULL COMMENT '课程ID',
    status          TINYINT DEFAULT 1 COMMENT '0=已取消,1=学习中',
    progress        TINYINT DEFAULT 0 COMMENT '学习进度百分比 0-100',
    last_lesson_id  BIGINT COMMENT '最后学习的课时ID',
    enroll_time     DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    update_time     DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_course (user_id, course_id),
    INDEX idx_user_status (user_id, status),
    INDEX idx_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选课报名表';

CREATE TABLE IF NOT EXISTS learning_progress (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL COMMENT '用户ID',
    course_id       BIGINT NOT NULL COMMENT '课程ID',
    lesson_id       BIGINT NOT NULL COMMENT '课时ID',
    watched_seconds INT DEFAULT 0 COMMENT '累计观看秒数',
    last_position   INT DEFAULT 0 COMMENT '上次播放位置(秒)',
    finished        TINYINT DEFAULT 0 COMMENT '0=未完成,1=已完成',
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_lesson (user_id, lesson_id),
    INDEX idx_user_course (user_id, course_id),
    INDEX idx_lesson (lesson_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习进度表';
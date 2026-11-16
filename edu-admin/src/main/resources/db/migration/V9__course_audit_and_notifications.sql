-- ============================================
-- V9: 课程审核流 + 站内通知 + 教师演示数据
-- 课程状态：0=草稿, 1=已发布, 2=已下架, 3=待审核, 4=审核驳回
-- 可重复执行：是（ADD COLUMN 依赖 V9 只执行一次；其余 INSERT/UPDATE 幂等）
-- ============================================

ALTER TABLE course_info
    ADD COLUMN review_note VARCHAR(512) NULL COMMENT '审核意见' AFTER status,
    ADD COLUMN submit_time DATETIME NULL COMMENT '提交审核时间' AFTER review_note,
    ADD COLUMN review_time DATETIME NULL COMMENT '审核时间' AFTER submit_time;

CREATE TABLE IF NOT EXISTS sys_notification (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT NOT NULL COMMENT '接收用户ID',
    type        VARCHAR(32) NOT NULL DEFAULT 'SYSTEM' COMMENT 'COURSE_AUDIT/SYSTEM',
    title       VARCHAR(128) NOT NULL COMMENT '标题',
    content     VARCHAR(512) COMMENT '内容',
    link        VARCHAR(255) COMMENT '前端跳转路径',
    read_flag   TINYINT NOT NULL DEFAULT 0 COMMENT '0=未读,1=已读',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_read (user_id, read_flag),
    INDEX idx_user_time (user_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内通知';

-- 教师演示账号：teacher / teacher123
INSERT IGNORE INTO sys_user (id, username, password, nickname, role, status) VALUES
(2, 'teacher', '$2a$10$0Iblev.PO8LlKh/D8VSiy.V1fTGWATorQkp5T/4YSilQPZ2hE3qJC', '林清老师', 'TEACHER', 1);

INSERT IGNORE INTO sys_teacher
(id, user_id, real_name, title, introduction, achievements, fan_count, course_count, rating) VALUES
(1, 2, '林清', '资深全栈工程师 / 前大厂技术专家',
 '10 年互联网研发与教学经验，擅长把复杂概念讲清楚。累计带过 3 万+ 学员，课程平均评分 4.9。',
 '主导过千万级用户产品架构；出版《从 0 到 1 做全栈项目》；多门课程进入平台畅销榜。',
 1280, 4, 4.9);

-- 把部分课程归属到教师账号，便于演示教师工作台
UPDATE course_info SET teacher_id = 2 WHERE id IN (100, 102, 105, 108) AND teacher_id = 1;

-- 教师名下的一门草稿课程，用于演示「提交审核 -> 管理员审核」
INSERT IGNORE INTO course_info
(id, teacher_id, category_id, name, subtitle, cover_image, description, price, original_price,
 lesson_count, total_duration, difficulty, status, student_count, rating, rating_count, tags, deleted) VALUES
(200, 2, 1, 'Go 微服务实战', '从零构建可扩展的 Go 微服务',
 '/covers/go.svg',
 '围绕真实业务场景，讲解 Go 微服务的拆分、通信、服务治理与可观测性，带你完成一个可上线的微服务项目。',
 0.00, 0.00, 4, 4800, 2, 0, 0, 0.0, 0, 'Go,微服务,后端', 0);

INSERT IGNORE INTO course_chapter (id, course_id, title, sort_order, is_free) VALUES
(2001, 200, '第一章 微服务基础', 1, 1),
(2002, 200, '第二章 服务治理', 2, 0);

INSERT IGNORE INTO course_lesson
(id, chapter_id, course_id, title, type, video_url, duration, sort_order, is_free, file_size) VALUES
(2001, 2001, 200, '为什么需要微服务', 1, '/videos/sample.mp4', 1200, 1, 1, 0),
(2002, 2001, 200, '服务拆分与边界', 1, '/videos/sample.mp4', 1200, 2, 0, 0),
(2003, 2002, 200, '服务注册与发现', 1, '/videos/sample.mp4', 1200, 1, 0, 0),
(2004, 2002, 200, '链路追踪与监控', 1, '/videos/sample.mp4', 1200, 2, 0, 0);
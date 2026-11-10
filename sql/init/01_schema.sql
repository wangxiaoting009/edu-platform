-- ============================================
-- 在线教育平台数据库初始化脚本
-- Database: edu_platform
-- Charset: utf8mb4
-- ============================================

CREATE DATABASE IF NOT EXISTS edu_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE edu_platform;

-- -------------------------------------------
-- 1. 用户与认证 (edu-system)
-- -------------------------------------------

CREATE TABLE IF NOT EXISTS sys_user (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    username        VARCHAR(64) NOT NULL UNIQUE COMMENT '用户名',
    password        VARCHAR(255) NOT NULL COMMENT '密码(BCrypt)',
    nickname        VARCHAR(64) COMMENT '昵称',
    avatar          VARCHAR(512) COMMENT '头像URL',
    email           VARCHAR(128) UNIQUE COMMENT '邮箱',
    phone           VARCHAR(20) UNIQUE COMMENT '手机号',
    gender          TINYINT DEFAULT 0 COMMENT '0=未知,1=男,2=女',
    role            VARCHAR(32) DEFAULT 'STUDENT' COMMENT 'STUDENT,TEACHER,ADMIN',
    status          TINYINT DEFAULT 1 COMMENT '0=禁用,1=启用',
    last_login_time DATETIME COMMENT '最后登录时间',
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0 COMMENT '逻辑删除 0=未删除 1=已删除',
    INDEX idx_phone (phone),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS sys_teacher (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL UNIQUE COMMENT '关联用户ID',
    real_name       VARCHAR(64) COMMENT '真实姓名',
    title           VARCHAR(128) COMMENT '职称',
    introduction    TEXT COMMENT '个人简介',
    achievements    TEXT COMMENT '成就',
    fan_count       INT DEFAULT 0 COMMENT '粉丝数',
    course_count    INT DEFAULT 0 COMMENT '课程数',
    rating          DECIMAL(2,1) DEFAULT 5.0 COMMENT '评分',
    FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师信息表';

-- -------------------------------------------
-- 2. 课程管理 (edu-course)
-- -------------------------------------------

CREATE TABLE IF NOT EXISTS course_category (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    parent_id       BIGINT DEFAULT 0 COMMENT '父分类ID,0=顶级',
    name            VARCHAR(64) NOT NULL COMMENT '分类名称',
    sort_order      INT DEFAULT 0 COMMENT '排序',
    icon            VARCHAR(255) COMMENT '图标',
    status          TINYINT DEFAULT 1 COMMENT '0=禁用,1=启用',
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程分类表';

CREATE TABLE IF NOT EXISTS course_info (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    teacher_id      BIGINT NOT NULL COMMENT '教师ID',
    category_id     BIGINT NOT NULL COMMENT '分类ID',
    name            VARCHAR(255) NOT NULL COMMENT '课程名称',
    subtitle        VARCHAR(512) COMMENT '副标题',
    cover_image     VARCHAR(512) COMMENT '封面图URL',
    description     LONGTEXT COMMENT '课程描述(富文本)',
    price           DECIMAL(10,2) DEFAULT 0.00 COMMENT '价格,0=免费',
    original_price  DECIMAL(10,2) COMMENT '原价',
    lesson_count    INT DEFAULT 0 COMMENT '课时数',
    total_duration  INT DEFAULT 0 COMMENT '总时长(秒)',
    difficulty      TINYINT DEFAULT 1 COMMENT '1=入门,2=中级,3=高级',
    status          TINYINT DEFAULT 0 COMMENT '0=草稿,1=已发布,2=已下架',
    student_count   INT DEFAULT 0 COMMENT '学生数',
    rating          DECIMAL(2,1) DEFAULT 0.0 COMMENT '评分',
    tags            VARCHAR(512) COMMENT '标签,逗号分隔',
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0,
    INDEX idx_teacher (teacher_id),
    INDEX idx_category (category_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程信息表';

CREATE TABLE IF NOT EXISTS course_chapter (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    course_id       BIGINT NOT NULL COMMENT '课程ID',
    title           VARCHAR(255) NOT NULL COMMENT '章节标题',
    sort_order      INT DEFAULT 0 COMMENT '排序',
    is_free         TINYINT DEFAULT 0 COMMENT '0=付费,1=免费试看',
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程章节表';

CREATE TABLE IF NOT EXISTS course_lesson (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    chapter_id      BIGINT NOT NULL COMMENT '章节ID',
    course_id       BIGINT NOT NULL COMMENT '课程ID',
    title           VARCHAR(255) NOT NULL COMMENT '课时标题',
    type            TINYINT DEFAULT 1 COMMENT '1=视频,2=文档,3=直播回放',
    video_url       VARCHAR(512) COMMENT '视频URL',
    document_url    VARCHAR(512) COMMENT '文档URL',
    duration        INT DEFAULT 0 COMMENT '时长(秒)',
    file_size       BIGINT DEFAULT 0 COMMENT '文件大小(字节)',
    sort_order      INT DEFAULT 0 COMMENT '排序',
    is_free         TINYINT DEFAULT 0 COMMENT '0=付费,1=免费试看',
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_chapter (chapter_id),
    INDEX idx_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程课时表';

-- -------------------------------------------
-- 3. 选课与学习进度
-- -------------------------------------------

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

-- -------------------------------------------
-- 4. 初始数据
-- -------------------------------------------

-- 默认管理员账号 (密码: admin123, BCrypt加密)
INSERT INTO sys_user (username, password, nickname, role, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '管理员', 'ADMIN', 1);

-- 默认分类
INSERT INTO course_category (parent_id, name, sort_order) VALUES
(0, '编程开发', 1),
(0, '设计创意', 2),
(0, '语言学习', 3),
(0, '职业考试', 4),
(1, 'Java', 1),
(1, 'Python', 2),
(1, '前端开发', 3),
(2, 'UI设计', 1),
(2, '平面设计', 2);

-- ============================================
-- V2: 初始数据
-- 说明：默认管理员、课程分类、示例课程/章节/课时
-- 可重复执行：是（INSERT IGNORE + 显式主键）
-- 默认账号：admin / admin123
-- ============================================

INSERT IGNORE INTO sys_user (id, username, password, nickname, role, status) VALUES
(1, 'admin', '$2a$10$LuGDLXQKcKeYjaQ1cqifguZ6TtnX50JGAheIlNudHUm83OopzjDha', '管理员', 'ADMIN', 1);

INSERT IGNORE INTO course_category (id, parent_id, name, sort_order) VALUES
(1, 0, '编程开发', 1),
(2, 0, '设计创意', 2),
(3, 0, '语言学习', 3),
(4, 0, '职业考试', 4),
(5, 1, 'Java', 1),
(6, 1, 'Python', 2),
(7, 1, '前端开发', 3),
(8, 2, 'UI设计', 1),
(9, 2, '平面设计', 2);

-- 示例课程（status=1 才会在公开列表展示）
INSERT IGNORE INTO course_info
(id, teacher_id, category_id, name, subtitle, cover_image, description, price, original_price,
 lesson_count, total_duration, difficulty, status, student_count, rating, tags, deleted) VALUES
(1, 1, 5, 'Java 从入门到精通', '零基础也能学会的 Java 系统课', NULL,
 '从环境搭建、基础语法到面向对象，带你系统掌握 Java 开发。', 199.00, 299.00,
 3, 5400, 1, 1, 128, 4.8, 'Java,后端,入门', 0),
(2, 1, 6, 'Python 数据分析实战', '用 Pandas 和 Matplotlib 做真实数据分析', NULL,
 '基于真实数据集，掌握数据分析的完整流程。', 0.00, NULL,
 2, 3600, 2, 1, 356, 4.7, 'Python,数据分析', 0),
(3, 1, 7, 'Vue3 前端工程化实践', '基于 Vite 的现代前端开发', NULL,
 '掌握 Vue3 组合式 API、Vite 构建与组件化开发。', 149.00, 199.00,
 2, 2700, 2, 1, 92, 4.6, 'Vue3,前端', 0),
(4, 1, 8, 'UI 设计基础', '从零开始建立设计审美', NULL,
 '学习设计原则、配色与排版，产出专业级界面。', 99.00, NULL,
 2, 1800, 1, 1, 61, 4.5, 'UI,设计', 0);

INSERT IGNORE INTO course_chapter (id, course_id, title, sort_order, is_free) VALUES
(1, 1, '第一章 环境搭建', 1, 1),
(2, 1, '第二章 基础语法', 2, 0),
(3, 2, '第一章 Pandas 入门', 1, 1),
(4, 2, '第二章 数据可视化', 2, 0),
(5, 3, '第一章 Vite 与工程结构', 1, 1),
(6, 3, '第二章 组件化开发', 2, 0),
(7, 4, '第一章 设计原则', 1, 1),
(8, 4, '第二章 配色与排版', 2, 0);

INSERT IGNORE INTO course_lesson (id, chapter_id, course_id, title, type, video_url, duration, sort_order, is_free) VALUES
(1, 1, 1, '安装 JDK 与 IDEA', 1, NULL, 1200, 1, 1),
(2, 1, 1, '第一个 Java 程序', 1, NULL, 900, 2, 1),
(3, 2, 1, '变量与数据类型', 1, NULL, 1500, 1, 0),
(4, 3, 2, 'Pandas 基础操作', 1, NULL, 1200, 1, 1),
(5, 4, 2, 'Matplotlib 绘图', 1, NULL, 1400, 1, 0),
(6, 5, 3, 'Vite 快速上手', 1, NULL, 1000, 1, 1),
(7, 6, 3, '组件通信', 1, NULL, 1200, 1, 0),
(8, 7, 4, '设计三原则', 1, NULL, 800, 1, 1),
(9, 8, 4, '色彩搭配入门', 1, NULL, 900, 1, 0);
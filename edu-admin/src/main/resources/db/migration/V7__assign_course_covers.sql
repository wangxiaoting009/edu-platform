-- ============================================
-- V7: 为示例课程分配本地 SVG 封面
-- 说明：封面文件位于 edu-web/public/covers/*.svg
-- 可重复执行：是（UPDATE 幂等）
-- ============================================

UPDATE course_info SET cover_image = '/covers/java.svg' WHERE id = 1;
UPDATE course_info SET cover_image = '/covers/python.svg' WHERE id = 2;
UPDATE course_info SET cover_image = '/covers/vue3.svg' WHERE id = 3;
UPDATE course_info SET cover_image = '/covers/ui-design.svg' WHERE id = 4;
UPDATE course_info SET cover_image = '/covers/ai-llm.svg' WHERE id = 100;
UPDATE course_info SET cover_image = '/covers/machine-learning.svg' WHERE id = 101;
UPDATE course_info SET cover_image = '/covers/sql.svg' WHERE id = 102;
UPDATE course_info SET cover_image = '/covers/power-bi.svg' WHERE id = 103;
UPDATE course_info SET cover_image = '/covers/product.svg' WHERE id = 104;
UPDATE course_info SET cover_image = '/covers/growth.svg' WHERE id = 105;
UPDATE course_info SET cover_image = '/covers/communication.svg' WHERE id = 106;
UPDATE course_info SET cover_image = '/covers/interview.svg' WHERE id = 107;
UPDATE course_info SET cover_image = '/covers/figma.svg' WHERE id = 108;
UPDATE course_info SET cover_image = '/covers/business-english.svg' WHERE id = 109;
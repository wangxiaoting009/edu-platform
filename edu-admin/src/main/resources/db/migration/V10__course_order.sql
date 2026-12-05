-- ============================================
-- V10: 课程订单（模拟支付）
-- 状态：0=待支付, 1=已支付, 2=已取消
-- 说明：付费课程必须先创建订单并支付成功，才能报名学习
-- ============================================

CREATE TABLE IF NOT EXISTS course_order (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no     VARCHAR(32)  NOT NULL COMMENT '订单号',
    user_id      BIGINT       NOT NULL COMMENT '下单用户ID',
    course_id    BIGINT       NOT NULL COMMENT '课程ID',
    course_name  VARCHAR(255) NOT NULL COMMENT '课程名称快照',
    teacher_id   BIGINT       NOT NULL COMMENT '讲师用户ID',
    amount       DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '订单金额',
    status       TINYINT      NOT NULL DEFAULT 0 COMMENT '0=待支付,1=已支付,2=已取消',
    pay_method   VARCHAR(32)  NULL COMMENT '支付方式，演示环境为 MOCK',
    pay_time     DATETIME     NULL COMMENT '支付时间',
    cancel_time  DATETIME     NULL COMMENT '取消时间',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_order_no (order_no),
    INDEX idx_user_status (user_id, status),
    INDEX idx_course (course_id),
    INDEX idx_status_time (status, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程订单';
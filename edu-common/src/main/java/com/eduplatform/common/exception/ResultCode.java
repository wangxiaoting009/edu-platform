package com.eduplatform.common.exception;

import lombok.Getter;

/**
 * 结果码枚举
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或token已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    // 用户相关 1xxx
    USER_NOT_FOUND(1001, "用户不存在"),
    USERNAME_EXISTS(1002, "用户名已存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    ACCOUNT_DISABLED(1004, "账号已被禁用"),
    CANNOT_MODIFY_SELF(1005, "不能修改自己的角色或状态"),
    ACCOUNT_LOCKED(1006, "登录失败次数过多，账号已锁定，请稍后再试"),

    // 课程相关 2xxx
    COURSE_NOT_FOUND(2001, "课程不存在"),
    CHAPTER_NOT_FOUND(2002, "章节不存在"),
    LESSON_NOT_FOUND(2003, "课时不存在"),
    NO_PERMISSION(2004, "无操作权限"),
    ALREADY_ENROLLED(2005, "已经报名过该课程"),
    NOT_ENROLLED(2006, "请先报名该课程"),
    CONTENT_EMPTY(2007, "请先添加章节和课时"),
    COURSE_STATUS_INVALID(2008, "当前课程状态不支持该操作"),
    PAYMENT_REQUIRED(2009, "请先完成课程支付"),
    ORDER_NOT_FOUND(2010, "订单不存在"),
    ORDER_STATUS_INVALID(2011, "当前订单状态不支持该操作");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}

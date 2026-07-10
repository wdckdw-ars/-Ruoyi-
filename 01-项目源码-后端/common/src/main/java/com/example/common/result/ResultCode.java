package com.example.common.result;

public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(400, "操作失败"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    USER_NOT_EXIST(1001, "用户不存在"),
    USER_PASSWORD_ERROR(1002, "密码错误"),
    USER_ALREADY_EXIST(1003, "用户已存在"),
    USER_DISABLED(1006, "账号已被禁用"),
    TOKEN_INVALID(1004, "token无效"),
    TOKEN_EXPIRED(1005, "token已过期"),

    DEPARTMENT_NOT_EXIST(2001, "科室不存在"),
    DOCTOR_NOT_EXIST(2002, "医生不存在"),
    SCHEDULE_NOT_EXIST(3001, "排班不存在"),
    SCHEDULE_FULL(3002, "排班已满"),
    REGISTRATION_NOT_EXIST(4001, "挂号记录不存在"),
    REGISTRATION_CANCELLED(4002, "挂号已取消");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
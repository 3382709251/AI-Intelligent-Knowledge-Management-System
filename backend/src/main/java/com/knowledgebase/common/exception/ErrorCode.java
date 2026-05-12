package com.knowledgebase.common.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {

    // 通用错误
    SUCCESS(200, "success"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或 token 已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "资源冲突"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    // 用户模块 1xxx
    USERNAME_EXISTS(1001, "用户名已存在"),
    EMAIL_EXISTS(1002, "邮箱已被注册"),
    USER_NOT_FOUND(1003, "用户不存在"),
    PASSWORD_ERROR(1004, "密码错误"),
    OLD_PASSWORD_ERROR(1005, "原密码错误"),

    // 笔记模块 2xxx
    NOTE_NOT_FOUND(2001, "笔记不存在"),
    NOTE_ACCESS_DENIED(2002, "无权操作此笔记"),

    // 分类模块 3xxx
    CATEGORY_NOT_FOUND(3001, "分类不存在"),
    CATEGORY_HAS_CHILDREN(3002, "分类下有子分类，无法删除"),
    CATEGORY_HAS_NOTES(3003, "分类下有笔记，无法删除"),
    CATEGORY_DEPTH_EXCEEDED(3004, "分类层级不能超过2级"),

    // 标签模块 4xxx
    TAG_NOT_FOUND(4001, "标签不存在"),
    TAG_NAME_EXISTS(4002, "标签名称已存在"),

    // AI 模块 5xxx
    AI_SERVICE_ERROR(5001, "AI 服务调用失败"),
    AI_RESPONSE_PARSE_ERROR(5002, "AI 返回结果解析失败"),
    AI_TIMEOUT(5003, "AI 服务响应超时");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}

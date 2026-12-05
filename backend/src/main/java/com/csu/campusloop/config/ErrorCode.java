package com.csu.campusloop.config;

/**
 * 11 组全站统一响应码枚举（共 24 个：1 个成功码 + 23 个 4 位分域失败码）。
 * 严格对齐《03-01 需求开发概要设计_V1.1》第四章（二）。
 */
public enum ErrorCode {

    SUCCESS(0, "ok"),

    // 10xx 认证与鉴权
    PARAM_ERROR(1001, "参数错误"),
    UNAUTHORIZED(1002, "请先登录"),
    FORBIDDEN(1003, "无权执行该操作"),
    LOGIN_FAILED(1004, "账号或密码错误"),
    ACCOUNT_DISABLED(1005, "账号已被停用，请联系管理员"),

    // 20xx 物品发布与管理
    INVALID_IMAGE(2001, "图片数量、大小或格式不合规"),
    INVALID_PRICE(2002, "寄售价格不合法或超过同类均价限制"),
    ITEM_LIMIT_EXCEEDED(2003, "同时在售及待审物品已达上限"),
    CREDIT_RESTRICTED(2004, "当前诚信积分受限，无法继续发布"),

    // 21xx 流转与核销
    ITEM_ALREADY_LOCKED(2101, "物品已被他人抢先锁定"),
    INVALID_STATE(2102, "当前状态不允许执行此操作"),
    INVALID_VERIFY_CODE(2103, "核销码无效或已使用"),
    ORDER_TIMEOUT_CLOSED(2104, "流转单已超时关闭"),

    // 22xx 技能与公益捐赠
    SKILL_LIMIT_EXCEEDED(2201, "同类有效技能数量已达上限"),
    CANNOT_INVITE_SELF(2202, "不可向自己发起技能邀约"),
    ITEM_NOT_DONATABLE(2203, "物品非本人所有或当前不可捐赠"),

    // 23xx 信用评价与密码
    DUPLICATE_REVIEW(2301, "请勿重复评价"),
    REVIEW_EXPIRED(2302, "已超过 7 天评价期限"),
    OLD_PASSWORD_WRONG(2303, "原密码错误"),

    // 24xx 主题活动
    ACTIVITY_QUOTA_FULL(2401, "活动名额已满"),
    DUPLICATE_ACTIVITY_JOIN(2402, "请勿重复报名该活动"),

    // 50xx 系统与外部依赖
    SYSTEM_ERROR(5001, "系统繁忙，请稍后重试"),
    DEPENDENCY_UNAVAILABLE(5002, "外部依赖服务暂不可用");

    private final int code;
    private final String msg;

    ErrorCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}

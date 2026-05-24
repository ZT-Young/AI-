package com.ecommerce.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 错误码枚举
 */
@Getter
@AllArgsConstructor
public enum ErrorCode implements IErrorCode {

    SUCCESS(200, "操作成功"),
    FAILED(500, "操作失败"),
    VALIDATE_FAILED(400, "参数错误"),
    UNAUTHORIZED(401, "未登录或token已过期"),
    FORBIDDEN(403, "没有相关权限"),
    NOT_FOUND(404, "资源不存在"),

    // 用户相关 1xxx
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_PASSWORD_ERROR(1002, "密码错误"),
    USER_DISABLED(1003, "用户已被禁用"),
    USER_EXISTS(1004, "用户已存在"),
    PHONE_EXISTS(1005, "手机号已被注册"),
    VERIFY_CODE_ERROR(1006, "验证码错误"),
    PHONE_FORMAT_ERROR(1007, "手机号格式不正确"),

    // 商品相关 2xxx
    PRODUCT_NOT_FOUND(2001, "商品不存在"),
    PRODUCT_OFF_SHELF(2002, "商品已下架"),
    SKU_NOT_FOUND(2003, "规格不存在"),
    STOCK_NOT_ENOUGH(2004, "库存不足"),

    // 订单相关 3xxx
    ORDER_NOT_FOUND(3001, "订单不存在"),
    ORDER_STATUS_ERROR(3002, "订单状态异常"),
    ORDER_EXPIRED(3003, "订单已过期"),
    ORDER_ALREADY_PAID(3004, "订单已支付"),

    // 支付相关 4xxx
    PAY_AMOUNT_ERROR(4001, "支付金额错误"),
    PAY_TYPE_ERROR(4002, "支付方式错误"),
    PAY_FAIL(4003, "支付失败"),

    // 售后相关 5xxx
    AFTERSALE_NOT_FOUND(5001, "售后单不存在"),
    AFTERSALE_STATUS_ERROR(5002, "售后状态异常"),

    // 客服相关 6xxx
    SESSION_NOT_FOUND(6001, "会话不存在"),
    STAFF_OFFLINE(6002, "客服不在线"),
    SESSION_ENDED(6003, "会话已结束"),

    // 营销相关 7xxx
    COUPON_NOT_FOUND(7001, "优惠券不存在"),
    COUPON_NOT_AVAILABLE(7002, "优惠券不可用"),
    COUPON_RECEIVED(7003, "优惠券已领取"),

    // 商家相关 8xxx
    MERCHANT_NOT_FOUND(8001, "商家不存在"),
    MERCHANT_AUDIT_FAILED(8002, "商家审核未通过");

    private final int code;
    private final String message;
}

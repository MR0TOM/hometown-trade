package com.hometown.common.api;

import lombok.Getter;

/**
 * 统一返回码枚举。前端按 code 判断需要跳转登录（401）还是普通提示。
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数不正确"),
    UNAUTHORIZED(401, "登录状态已失效，请重新登录"),
    FORBIDDEN(403, "没有该操作的权限"),
    NOT_FOUND(404, "请求的资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方式不支持"),
    INTERNAL_ERROR(500, "服务器开小差了，请稍后再试"),

    USERNAME_EXISTS(1001, "用户名已被占用"),
    USER_NOT_FOUND(1002, "用户不存在"),
    PASSWORD_ERROR(1003, "用户名或密码错误"),
    USER_DISABLED(1004, "账号已被禁用，请联系平台客服"),
    CAPTCHA_ERROR(1005, "验证码错误或已过期"),
    PHONE_EXISTS(1006, "手机号已注册"),
    OLD_PASSWORD_ERROR(1007, "原密码不正确"),

    PRODUCT_NOT_FOUND(2001, "商品不存在或已下架"),
    PRODUCT_OFF_SHELF(2002, "商品已下架"),
    STOCK_NOT_ENOUGH(2003, "库存不足，请调整购买数量"),
    CART_EMPTY(2004, "购物车中没有选中的商品"),
    ORDER_NOT_FOUND(2005, "订单不存在"),
    ORDER_STATUS_ERROR(2006, "当前订单状态不允许该操作"),
    SHOP_NOT_FOUND(2007, "店铺不存在"),
    SHOP_NOT_AUDITED(2008, "店铺尚未通过审核"),
    ADDRESS_NOT_FOUND(2009, "收货地址不存在"),
    REVIEW_EXISTS(2010, "该订单商品已评价"),

    FILE_TYPE_ERROR(3001, "只允许上传 jpg/png/webp 图片"),
    FILE_UPLOAD_ERROR(3002, "文件上传失败");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
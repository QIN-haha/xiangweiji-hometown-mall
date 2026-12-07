package com.xxgc.mall.common;

/**
 * 统一返回码枚举。
 */
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),
    PARAM_ERROR(400, "参数校验失败"),
    UNAUTHORIZED(401, "登录已过期，请重新登录"),
    FORBIDDEN(403, "没有访问权限"),
    NOT_FOUND(404, "请求的资源不存在"),
    LOGIN_ERROR(1001, "用户名或密码错误"),
    ACCOUNT_DISABLED(1002, "账号已被禁用"),
    CAPTCHA_ERROR(1003, "验证码错误"),
    USERNAME_EXISTS(1004, "用户名已存在"),
    DATA_EXISTS(1005, "数据已存在"),
    STOCK_NOT_ENOUGH(2001, "商品库存不足"),
    PRODUCT_OFF_SALE(2002, "商品已下架"),
    ORDER_STATUS_ERROR(2003, "订单状态不允许该操作"),
    SHOP_NOT_APPROVED(2004, "店铺尚未通过审核"),
    SHOP_EXISTS(2005, "您已经提交过入驻申请"),
    CART_EMPTY(2006, "购物车中没有选中的商品"),
    ADDRESS_REQUIRED(2007, "请选择收货地址"),
    REPEAT_REVIEW(2008, "该商品已经评价过了"),
    PURCHASE_LIMIT(2009, "每单限购 20 件，请调整数量");

    private final int code;
    private final String msg;

    ResultCode(int code, String msg) {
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

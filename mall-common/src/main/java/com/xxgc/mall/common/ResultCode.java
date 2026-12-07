package com.xxgc.mall.common;

/**
 * 统一返回码枚举。
 *
 * @author 秦建业
 */
public enum ResultCode {

    /** 请求处理成功 */
    SUCCESS(200, "操作成功"),

    /** 未归类的业务失败 */
    FAIL(500, "操作失败"),

    /** 请求参数未通过校验 */
    PARAM_ERROR(400, "参数校验失败"),

    /** 未携带令牌或令牌已过期 */
    UNAUTHORIZED(401, "登录已过期，请重新登录"),

    /** 已登录但角色不满足接口要求 */
    FORBIDDEN(403, "没有访问权限"),

    /** 目标数据不存在 */
    NOT_FOUND(404, "请求的资源不存在"),

    /** 用户名与密码不匹配 */
    LOGIN_ERROR(1001, "用户名或密码错误"),

    /** 账号被管理员禁用 */
    ACCOUNT_DISABLED(1002, "账号已被禁用"),

    /** 图形验证码校验失败 */
    CAPTCHA_ERROR(1003, "验证码错误"),

    /** 注册时用户名重复 */
    USERNAME_EXISTS(1004, "用户名已存在"),

    /** 触发唯一约束冲突 */
    DATA_EXISTS(1005, "数据已存在"),

    /** 扣减库存时库存不足 */
    STOCK_NOT_ENOUGH(2001, "商品库存不足"),

    /** 商品已下架或不存在 */
    PRODUCT_OFF_SALE(2002, "商品已下架"),

    /** 当前订单状态不允许该操作 */
    ORDER_STATUS_ERROR(2003, "订单状态不允许该操作"),

    /** 店铺尚未通过审核 */
    SHOP_NOT_APPROVED(2004, "店铺尚未通过审核"),

    /** 重复提交店铺入驻申请 */
    SHOP_EXISTS(2005, "您已经提交过入驻申请"),

    /** 购物车中没有勾选的商品 */
    CART_EMPTY(2006, "购物车中没有选中的商品"),

    /** 缺少有效的收货地址 */
    ADDRESS_REQUIRED(2007, "请选择收货地址"),

    /** 同一订单商品重复评价 */
    REPEAT_REVIEW(2008, "该商品已经评价过了"),

    /** 单笔订单超过限购数量 */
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

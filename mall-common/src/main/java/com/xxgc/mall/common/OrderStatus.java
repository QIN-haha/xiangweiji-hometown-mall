package com.xxgc.mall.common;

/**
 * 订单状态常量，取值与 orders.status 字段一一对应。
 *
 * @author 秦建业
 */
public final class OrderStatus {

    /** 待支付 */
    public static final int PENDING_PAYMENT = 0;

    /** 已支付，等待商家发货 */
    public static final int PAID = 1;

    /** 已发货，等待买家收货 */
    public static final int SHIPPED = 2;

    /** 已完成 */
    public static final int FINISHED = 3;

    /** 已取消 */
    public static final int CANCELLED = 4;

    /** 退款中，等待商家处理 */
    public static final int REFUNDING = 5;

    /** 已退款 */
    public static final int REFUNDED = 6;

    private OrderStatus() {
    }
}

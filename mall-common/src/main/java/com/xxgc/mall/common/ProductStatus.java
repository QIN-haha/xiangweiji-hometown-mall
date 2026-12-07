package com.xxgc.mall.common;

/**
 * 商品状态常量，取值与 product.status 字段一一对应。
 *
 * @author 秦建业
 */
public final class ProductStatus {

    /** 待平台审核 */
    public static final int PENDING_AUDIT = 0;

    /** 审核通过，已上架 */
    public static final int ON_SALE = 1;

    /** 已下架 */
    public static final int OFF_SHELF = 2;

    /** 审核驳回 */
    public static final int REJECTED = 3;

    private ProductStatus() {
    }
}

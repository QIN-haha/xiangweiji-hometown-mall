package com.xxgc.mall.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 购物车列表的展示对象
 *
 * @author 秦建业
 */
@Data
public class CartVO {

    private Long id;
    private Long productId;
    private String productName;
    private String mainImage;
    private BigDecimal price;
    private Integer stock;
    private Integer quantity;
    private Integer checked;
    private Long shopId;
    private String shopName;
    private String origin;
    private String unit;
    private Integer status;
    private BigDecimal subtotal;
}

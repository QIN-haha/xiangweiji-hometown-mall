package com.xxgc.mall.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xxgc.mall.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 订单明细，下单时保存商品快照。
 *
 * @author 秦建业
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_item")
public class OrderItem extends BaseEntity {

    private Long orderId;
    private Long productId;
    private String productName;
    private String productImage;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal subtotal;
    private Integer reviewed;
}

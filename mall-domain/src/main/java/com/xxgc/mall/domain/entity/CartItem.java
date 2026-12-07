package com.xxgc.mall.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xxgc.mall.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 购物车条目。
 *
 * @author 秦建业
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("cart_item")
public class CartItem extends BaseEntity {

    private Long userId;
    private Long productId;
    private Integer quantity;
    private Integer checked;
}

package com.xxgc.mall.domain.vo;

import com.xxgc.mall.domain.entity.Shop;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ShopVO extends Shop {

    private Long productCount;
    private Long orderCount;
    private String ownerName;
}

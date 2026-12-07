package com.xxgc.mall.domain.vo;

import com.xxgc.mall.domain.entity.Shop;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 店铺信息的展示对象
 *
 * @author 秦建业
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopVO extends Shop {

    private Long productCount;
    private Long orderCount;
    private String ownerName;
}

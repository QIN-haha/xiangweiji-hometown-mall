package com.xxgc.mall.domain.dto;

import lombok.Data;

import java.util.List;

@Data
public class OrderCreateDTO {

    private Long addressId;
    private String remark;
    /** true 表示从购物车选中项下单，false 表示立即购买 */
    private Boolean fromCart = Boolean.FALSE;
    private List<Item> items;

    @Data
    public static class Item {
        private Long productId;
        private Integer quantity;
    }
}

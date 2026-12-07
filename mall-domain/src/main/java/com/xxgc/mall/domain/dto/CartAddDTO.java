package com.xxgc.mall.domain.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 加入购物车的提交参数
 *
 * @author 秦建业
 */
@Data
public class CartAddDTO {

    @NotNull(message = "商品不能为空")
    private Long productId;

    @Min(value = 1, message = "数量至少为 1")
    private Integer quantity;
}

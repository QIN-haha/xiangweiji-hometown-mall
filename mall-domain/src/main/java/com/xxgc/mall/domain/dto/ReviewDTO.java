package com.xxgc.mall.domain.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 发表商品评价的提交参数
 *
 * @author 秦建业
 */
@Data
public class ReviewDTO {

    @NotNull(message = "订单不能为空")
    private Long orderId;

    @NotNull(message = "商品不能为空")
    private Long productId;

    @Min(value = 1, message = "评分最低为 1 分")
    @Max(value = 5, message = "评分最高为 5 分")
    private Integer rating;

    @NotBlank(message = "请填写评价内容")
    private String content;

    private String images;
}

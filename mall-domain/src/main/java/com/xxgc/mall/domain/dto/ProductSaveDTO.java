package com.xxgc.mall.domain.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class ProductSaveDTO {

    private Long id;

    @NotNull(message = "请选择分类")
    private Long categoryId;

    @NotBlank(message = "请输入商品名称")
    private String name;

    private String subtitle;
    private String mainImage;
    private String detailImages;

    @NotNull(message = "请输入价格")
    @DecimalMin(value = "0.01", message = "价格必须大于 0")
    private BigDecimal price;

    private BigDecimal originalPrice;

    @Min(value = 0, message = "库存不能为负数")
    private Integer stock = 0;

    private String unit = "份";
    private String origin;
    private String spec;
    private String description;
    private Integer isHot = 0;
    private Integer isNew = 1;
}

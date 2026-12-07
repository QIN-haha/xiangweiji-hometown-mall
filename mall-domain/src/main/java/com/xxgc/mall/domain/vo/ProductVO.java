package com.xxgc.mall.domain.vo;

import com.xxgc.mall.domain.entity.Product;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class ProductVO extends Product {

    private String shopName;
    private String categoryName;
    private Boolean favorite = Boolean.FALSE;
    private BigDecimal rating;
    private Integer reviewCount;
}

package com.xxgc.mall.domain.vo;

import com.xxgc.mall.domain.entity.Product;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 商品列表与详情的展示对象
 *
 * @author 秦建业
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductVO extends Product {

    private String shopName;
    private String categoryName;
    private Boolean favorite;
    private BigDecimal rating;
    private Integer reviewCount;
}

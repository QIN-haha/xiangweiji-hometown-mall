package com.xxgc.mall.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xxgc.mall.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 商品。
 *
 * @author 秦建业
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("product")
public class Product extends BaseEntity {

    private Long shopId;
    private Long categoryId;
    private String name;
    private String subtitle;
    private String mainImage;
    private String detailImages;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stock;
    private Integer sales;
    private String unit;
    private String origin;
    private String spec;
    private String description;
    /** 0 待审核 1 在售 2 下架 3 驳回 */
    private Integer status;
    private String rejectReason;
    private Integer isHot;
    private Integer isNew;
}

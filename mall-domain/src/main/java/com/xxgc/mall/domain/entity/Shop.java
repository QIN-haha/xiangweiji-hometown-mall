package com.xxgc.mall.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xxgc.mall.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 商家店铺。
 *
 * @author 秦建业
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("shop")
public class Shop extends BaseEntity {

    private Long userId;
    private String name;
    private String logo;
    private String description;
    private String province;
    private String city;
    private String address;
    private String contactName;
    private String contactPhone;
    private String licenseNo;
    /** 0 待审核 1 正常 2 驳回 3 停用 */
    private Integer status;
    private String rejectReason;
    private BigDecimal rating;
    private Integer salesCount;
}

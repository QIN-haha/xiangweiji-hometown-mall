package com.xxgc.mall.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xxgc.mall.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 物流信息。
 *
 * @author 秦建业
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("logistics")
public class Logistics extends BaseEntity {

    private Long orderId;
    private String company;
    private String trackingNo;
    private String status;
}

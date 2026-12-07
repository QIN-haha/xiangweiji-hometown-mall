package com.xxgc.mall.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xxgc.mall.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 审核记录，记录店铺入驻与商品上架的审核过程。
 *
 * @author 秦建业
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("audit_record")
public class AuditRecord extends BaseEntity {

    private String targetType;
    private Long targetId;
    private String targetName;
    private Long auditorId;
    private String auditorName;
    private Integer result;
    private String remark;
}

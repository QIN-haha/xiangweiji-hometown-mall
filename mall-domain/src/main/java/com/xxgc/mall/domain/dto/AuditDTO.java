package com.xxgc.mall.domain.dto;

import lombok.Data;

/**
 * 店铺或商品审核的提交参数
 *
 * @author 秦建业
 */
@Data
public class AuditDTO {

    /** true 通过，false 驳回 */
    private Boolean pass;
    private String reason;
}

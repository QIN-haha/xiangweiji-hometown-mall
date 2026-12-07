package com.xxgc.mall.domain.dto;

import lombok.Data;

@Data
public class AuditDTO {

    /** true 通过，false 驳回 */
    private Boolean pass;
    private String reason;
}

package com.xxgc.mall.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ShipDTO {

    @NotBlank(message = "请选择物流公司")
    private String company;

    @NotBlank(message = "请输入运单号")
    private String trackingNo;
}

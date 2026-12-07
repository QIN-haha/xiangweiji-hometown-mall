package com.xxgc.mall.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class AddressDTO {

    private Long id;

    @NotBlank(message = "请输入收货人")
    private String receiverName;

    @NotBlank(message = "请输入联系电话")
    private String phone;

    private String province;
    private String city;
    private String district;

    @NotBlank(message = "请输入详细地址")
    private String detail;

    private Integer isDefault = 0;
}

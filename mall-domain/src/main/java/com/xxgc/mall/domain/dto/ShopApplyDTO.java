package com.xxgc.mall.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 店铺入驻申请的提交参数
 *
 * @author 秦建业
 */
@Data
public class ShopApplyDTO {

    @NotBlank(message = "请输入店铺名称")
    private String name;

    private String description;
    private String province;
    private String city;
    private String address;

    @NotBlank(message = "请输入联系人")
    private String contactName;

    @NotBlank(message = "请输入联系电话")
    private String contactPhone;

    private String licenseNo;
}

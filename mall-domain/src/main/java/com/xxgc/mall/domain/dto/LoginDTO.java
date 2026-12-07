package com.xxgc.mall.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 登录请求参数
 *
 * @author 秦建业
 */
@Data
public class LoginDTO {

    @NotBlank(message = "请输入用户名")
    private String username;

    @NotBlank(message = "请输入密码")
    private String password;

    private String captcha;
    private String captchaKey;
}

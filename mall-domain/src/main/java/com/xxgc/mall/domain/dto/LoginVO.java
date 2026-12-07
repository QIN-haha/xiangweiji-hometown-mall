package com.xxgc.mall.domain.dto;

import lombok.Data;

/**
 * 登录成功后返回的令牌与账号信息
 *
 * @author 秦建业
 */
@Data
public class LoginVO {

    private String token;
    private Long userId;
    private String username;
    private String realName;
    private String role;
    private String avatar;
    private Long shopId;
    private Integer shopStatus;
}

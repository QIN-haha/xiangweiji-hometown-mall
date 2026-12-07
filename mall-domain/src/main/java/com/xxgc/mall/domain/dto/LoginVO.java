package com.xxgc.mall.domain.dto;

import lombok.Data;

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

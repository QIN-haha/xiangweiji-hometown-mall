package com.xxgc.mall.domain.dto;

import lombok.Data;

/**
 * 修改个人资料的提交参数
 *
 * @author 秦建业
 */
@Data
public class ProfileDTO {

    private String realName;
    private String nickname;
    private String phone;
    private String email;
    private String avatar;
}

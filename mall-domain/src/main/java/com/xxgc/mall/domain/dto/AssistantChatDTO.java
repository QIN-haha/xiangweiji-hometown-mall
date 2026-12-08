package com.xxgc.mall.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 悬浮助手提问参数。
 *
 * @author 秦建业
 */
@Data
public class AssistantChatDTO {

    @Size(max = 24, message = "省份名称过长")
    private String province;

    @NotBlank(message = "请输入想了解的问题")
    @Size(max = 300, message = "问题请控制在 300 字以内")
    private String message;
}

package com.xxgc.mall.domain.regional;

import lombok.Data;

import java.util.List;

/**
 * 悬浮助手回答及运行状态。
 *
 * @author 秦建业
 */
@Data
public class AssistantAnswer {

    private String province;
    private String answer;
    private String mode;
    private boolean online;
    private List<String> suggestions;
}

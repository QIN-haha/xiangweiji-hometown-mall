package com.xxgc.mall.domain.regional;

import lombok.Data;

/**
 * 地区筛选卡片使用的省份摘要。
 *
 * @author 秦建业
 */
@Data
public class ProvinceSummary {

    private String name;
    private String shortName;
    private String adcode;
    private String region;
    private String tagline;
    private String description;
    private int specialtyCount;
}

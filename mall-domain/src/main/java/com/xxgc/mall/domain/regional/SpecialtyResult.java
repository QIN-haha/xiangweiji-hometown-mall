package com.xxgc.mall.domain.regional;

import lombok.Data;

import java.util.List;

/**
 * 指定省份的特产推荐结果。
 *
 * @author 秦建业
 */
@Data
public class SpecialtyResult {

    private ProvinceSummary province;
    private int total;
    private List<SpecialtyView> specialties;
}

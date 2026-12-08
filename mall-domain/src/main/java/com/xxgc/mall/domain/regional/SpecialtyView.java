package com.xxgc.mall.domain.regional;

import lombok.Data;

import java.util.List;

/**
 * 前端展示的特产条目。
 *
 * @author 秦建业
 */
@Data
public class SpecialtyView {

    private String id;
    private String name;
    private String place;
    private String category;
    private String reason;
    private List<String> tags;
}

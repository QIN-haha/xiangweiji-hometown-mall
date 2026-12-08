package com.xxgc.mall.domain.regional;

import lombok.Data;

import java.util.List;

/**
 * 餐厅实时查询结果，包含可展示的降级状态。
 *
 * @author 秦建业
 */
@Data
public class RestaurantResult {

    private String province;
    private String status;
    private boolean available;
    private String message;
    private String source;
    private String updatedAt;
    private int count;
    private List<RestaurantInfo> restaurants;
}

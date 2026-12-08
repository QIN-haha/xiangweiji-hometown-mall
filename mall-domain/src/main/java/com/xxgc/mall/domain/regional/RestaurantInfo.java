package com.xxgc.mall.domain.regional;

import lombok.Data;

import java.util.List;

/**
 * 高德地点搜索返回的餐厅摘要。
 *
 * @author 秦建业
 */
@Data
public class RestaurantInfo {

    private String id;
    private String name;
    private String type;
    private String address;
    private String telephone;
    private String rating;
    private String cost;
    private String openTime;
    private String province;
    private String city;
    private String district;
    private String longitude;
    private String latitude;
    private String photoUrl;
    private String mapUrl;
    private List<String> tags;
}

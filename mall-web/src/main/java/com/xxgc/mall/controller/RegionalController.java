package com.xxgc.mall.controller;

import com.xxgc.mall.common.ApiResponse;
import com.xxgc.mall.domain.regional.ProvinceCatalog;
import com.xxgc.mall.domain.regional.ProvinceSummary;
import com.xxgc.mall.domain.regional.RestaurantResult;
import com.xxgc.mall.domain.regional.SpecialtyResult;
import com.xxgc.mall.service.AmapRestaurantService;
import com.xxgc.mall.service.RegionalCatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 全国省份风物与高德餐饮推荐接口。
 *
 * @author 秦建业
 */
@Tag(name = "寻味地图")
@RestController
@RequestMapping("/api/regional")
public class RegionalController {

    @Resource
    private RegionalCatalogService catalogService;

    @Resource
    private AmapRestaurantService restaurantService;

    @Operation(summary = "省份目录与推荐规模")
    @GetMapping("/provinces")
    public ApiResponse<Map<String, Object>> provinces() {
        List<ProvinceSummary> provinces = catalogService.provinces();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("provinces", provinces);
        data.put("provinceCount", provinces.size());
        data.put("specialtyCount", catalogService.allCatalogs().stream()
                .mapToInt(item -> item.getSpecialties().size()).sum());
        data.put("restaurantsPerProvince", 20);
        return ApiResponse.ok(data);
    }

    @Operation(summary = "按省查询十种精选特产")
    @GetMapping("/specialties")
    public ApiResponse<SpecialtyResult> specialties(
            @RequestParam(defaultValue = "河南") String province) {
        return ApiResponse.ok(catalogService.specialties(province));
    }

    @Operation(summary = "按省查询二十家高德餐厅")
    @GetMapping("/restaurants")
    public ApiResponse<RestaurantResult> restaurants(
            @RequestParam(defaultValue = "河南") String province) {
        ProvinceCatalog catalog = catalogService.resolve(province);
        return ApiResponse.ok(restaurantService.search(catalog));
    }
}

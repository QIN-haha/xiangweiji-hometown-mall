package com.xxgc.mall.controller;

import com.xxgc.mall.common.PageResult;
import com.xxgc.mall.common.ApiResponse;
import com.xxgc.mall.common.UserContext;
import com.xxgc.mall.domain.entity.Banner;
import com.xxgc.mall.domain.entity.Category;
import com.xxgc.mall.domain.entity.Review;
import com.xxgc.mall.domain.vo.ProductVO;
import com.xxgc.mall.domain.vo.ShopVO;
import com.xxgc.mall.service.ProductService;
import com.xxgc.mall.service.ShopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 商品、分类、店铺与评价的公开浏览接口。
 *
 * @author 秦建业
 */
@Tag(name = "商品与店铺")
@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Resource
    private ProductService productService;

    @Resource
    private ShopService shopService;

    @Operation(summary = "商品分页搜索")
    @GetMapping
    public ApiResponse<PageResult<ProductVO>> page(@RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) Long categoryId,
                                         @RequestParam(required = false) Long shopId,
                                         @RequestParam(defaultValue = "default") String sort,
                                         @RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "12") int pageSize) {
        return ApiResponse.ok(productService.pageProducts(keyword, categoryId, shopId, sort,
                pageNum, pageSize, UserContext.getUserId()));
    }

    @Operation(summary = "热销商品")
    @GetMapping("/hot")
    public ApiResponse<List<ProductVO>> hot(@RequestParam(defaultValue = "8") int limit) {
        return ApiResponse.ok(productService.hotProducts(limit, UserContext.getUserId()));
    }

    @Operation(summary = "上新商品")
    @GetMapping("/new")
    public ApiResponse<List<ProductVO>> newProducts(@RequestParam(defaultValue = "8") int limit) {
        return ApiResponse.ok(productService.newProducts(limit, UserContext.getUserId()));
    }

    @Operation(summary = "商品分类树")
    @GetMapping("/categories")
    public ApiResponse<List<Map<String, Object>>> categories() {
        return ApiResponse.ok(productService.categoryTree());
    }

    @Operation(summary = "首页轮播图")
    @GetMapping("/banners")
    public ApiResponse<List<Banner>> banners() {
        return ApiResponse.ok(productService.banners());
    }

    @Operation(summary = "推荐店铺")
    @GetMapping("/shops")
    public ApiResponse<List<ShopVO>> shops(@RequestParam(defaultValue = "4") int limit) {
        return ApiResponse.ok(shopService.approvedShops(limit));
    }

    @Operation(summary = "店铺详情")
    @GetMapping("/shops/{id}")
    public ApiResponse<ShopVO> shopDetail(@PathVariable Long id) {
        return ApiResponse.ok(shopService.detail(id));
    }

    @Operation(summary = "店内商品")
    @GetMapping("/shops/{id}/products")
    public ApiResponse<PageResult<ProductVO>> shopProducts(@PathVariable Long id,
                                                 @RequestParam(defaultValue = "1") int pageNum,
                                                 @RequestParam(defaultValue = "12") int pageSize) {
        return ApiResponse.ok(productService.pageProducts(null, null, id, "sales",
                pageNum, pageSize, UserContext.getUserId()));
    }

    @Operation(summary = "商品详情")
    @GetMapping("/{id}")
    public ApiResponse<ProductVO> detail(@PathVariable Long id) {
        return ApiResponse.ok(productService.detail(id, UserContext.getUserId()));
    }

    @Operation(summary = "商品评价列表")
    @GetMapping("/{id}/reviews")
    public ApiResponse<PageResult<Review>> reviews(@PathVariable Long id,
                                         @RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "5") int pageSize) {
        return ApiResponse.ok(productService.reviews(id, pageNum, pageSize));
    }
}

package com.xxgc.mall.controller;

import com.xxgc.mall.common.PageResult;
import com.xxgc.mall.common.R;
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
    public R<PageResult<ProductVO>> page(@RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) Long categoryId,
                                         @RequestParam(required = false) Long shopId,
                                         @RequestParam(defaultValue = "default") String sort,
                                         @RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "12") int pageSize) {
        return R.ok(productService.pageProducts(keyword, categoryId, shopId, sort,
                pageNum, pageSize, UserContext.getUserId()));
    }

    @Operation(summary = "热销商品")
    @GetMapping("/hot")
    public R<List<ProductVO>> hot(@RequestParam(defaultValue = "8") int limit) {
        return R.ok(productService.hotProducts(limit, UserContext.getUserId()));
    }

    @Operation(summary = "上新商品")
    @GetMapping("/new")
    public R<List<ProductVO>> newProducts(@RequestParam(defaultValue = "8") int limit) {
        return R.ok(productService.newProducts(limit, UserContext.getUserId()));
    }

    @Operation(summary = "商品分类树")
    @GetMapping("/categories")
    public R<List<Map<String, Object>>> categories() {
        return R.ok(productService.categoryTree());
    }

    @Operation(summary = "首页轮播图")
    @GetMapping("/banners")
    public R<List<Banner>> banners() {
        return R.ok(productService.banners());
    }

    @Operation(summary = "推荐店铺")
    @GetMapping("/shops")
    public R<List<ShopVO>> shops(@RequestParam(defaultValue = "4") int limit) {
        return R.ok(shopService.approvedShops(limit));
    }

    @Operation(summary = "店铺详情")
    @GetMapping("/shops/{id}")
    public R<ShopVO> shopDetail(@PathVariable Long id) {
        return R.ok(shopService.detail(id));
    }

    @Operation(summary = "店内商品")
    @GetMapping("/shops/{id}/products")
    public R<PageResult<ProductVO>> shopProducts(@PathVariable Long id,
                                                 @RequestParam(defaultValue = "1") int pageNum,
                                                 @RequestParam(defaultValue = "12") int pageSize) {
        return R.ok(productService.pageProducts(null, null, id, "sales",
                pageNum, pageSize, UserContext.getUserId()));
    }

    @Operation(summary = "商品详情")
    @GetMapping("/{id}")
    public R<ProductVO> detail(@PathVariable Long id) {
        return R.ok(productService.detail(id, UserContext.getUserId()));
    }

    @Operation(summary = "商品评价列表")
    @GetMapping("/{id}/reviews")
    public R<PageResult<Review>> reviews(@PathVariable Long id,
                                         @RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "5") int pageSize) {
        return R.ok(productService.reviews(id, pageNum, pageSize));
    }
}

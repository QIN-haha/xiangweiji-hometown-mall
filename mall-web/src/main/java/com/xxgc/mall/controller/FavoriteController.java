package com.xxgc.mall.controller;

import com.xxgc.mall.common.ApiResponse;
import com.xxgc.mall.common.UserContext;
import com.xxgc.mall.domain.vo.ProductVO;
import com.xxgc.mall.service.FavoriteService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 收藏接口。
 *
 * @author 秦建业
 */
@Tag(name = "商品收藏")
@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    @Resource
    private FavoriteService favoriteService;

    @GetMapping
    public ApiResponse<List<ProductVO>> list() {
        return ApiResponse.ok(favoriteService.list(UserContext.getUserId()));
    }

    @PostMapping("/{productId}")
    public ApiResponse<Void> add(@PathVariable Long productId) {
        favoriteService.add(UserContext.getUserId(), productId);
        return ApiResponse.ok("已收藏", null);
    }

    @DeleteMapping("/{productId}")
    public ApiResponse<Void> remove(@PathVariable Long productId) {
        favoriteService.remove(UserContext.getUserId(), productId);
        return ApiResponse.ok("已取消收藏", null);
    }
}

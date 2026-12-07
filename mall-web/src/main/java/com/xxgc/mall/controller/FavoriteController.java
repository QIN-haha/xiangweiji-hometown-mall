package com.xxgc.mall.controller;

import com.xxgc.mall.common.R;
import com.xxgc.mall.common.UserContext;
import com.xxgc.mall.domain.vo.ProductVO;
import com.xxgc.mall.service.FavoriteService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 收藏接口。
 */
@Tag(name = "商品收藏")
@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    @Resource
    private FavoriteService favoriteService;

    @GetMapping
    public R<List<ProductVO>> list() {
        return R.ok(favoriteService.list(UserContext.getUserId()));
    }

    @PostMapping("/{productId}")
    public R<Void> add(@PathVariable Long productId) {
        favoriteService.add(UserContext.getUserId(), productId);
        return R.ok("已收藏", null);
    }

    @DeleteMapping("/{productId}")
    public R<Void> remove(@PathVariable Long productId) {
        favoriteService.remove(UserContext.getUserId(), productId);
        return R.ok("已取消收藏", null);
    }
}

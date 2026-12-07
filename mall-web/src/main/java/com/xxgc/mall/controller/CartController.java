package com.xxgc.mall.controller;

import com.xxgc.mall.common.ApiResponse;
import com.xxgc.mall.common.UserContext;
import com.xxgc.mall.domain.dto.CartAddDTO;
import com.xxgc.mall.domain.vo.CartVO;
import com.xxgc.mall.service.CartService;
import com.xxgc.mall.web.OperationLog;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 购物车接口。
 *
 * @author 秦建业
 */
@Tag(name = "购物车")
@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Resource
    private CartService cartService;

    @GetMapping
    public ApiResponse<List<CartVO>> list() {
        return ApiResponse.ok(cartService.list(UserContext.getUserId()));
    }

    @OperationLog("加入购物车")
    @PostMapping
    public ApiResponse<Void> add(@Valid @RequestBody CartAddDTO dto) {
        cartService.add(UserContext.getUserId(), dto.getProductId(), dto.getQuantity());
        return ApiResponse.ok("已加入购物车", null);
    }

    @OperationLog("修改购物车")
    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        cartService.updateItem(UserContext.getUserId(), id, body.get("quantity"), body.get("checked"));
        return ApiResponse.ok();
    }

    @OperationLog("移除购物车商品")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> remove(@PathVariable Long id) {
        cartService.removeItem(UserContext.getUserId(), id);
        return ApiResponse.ok("已移除", null);
    }

    @DeleteMapping
    public ApiResponse<Void> clear() {
        cartService.clear(UserContext.getUserId());
        return ApiResponse.ok("购物车已清空", null);
    }
}

package com.xxgc.mall.controller;

import com.xxgc.mall.common.R;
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
 */
@Tag(name = "购物车")
@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Resource
    private CartService cartService;

    @GetMapping
    public R<List<CartVO>> list() {
        return R.ok(cartService.list(UserContext.getUserId()));
    }

    @OperationLog("加入购物车")
    @PostMapping
    public R<Void> add(@Valid @RequestBody CartAddDTO dto) {
        cartService.add(UserContext.getUserId(), dto.getProductId(), dto.getQuantity());
        return R.ok("已加入购物车", null);
    }

    @OperationLog("修改购物车")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        cartService.updateItem(UserContext.getUserId(), id, body.get("quantity"), body.get("checked"));
        return R.ok();
    }

    @OperationLog("移除购物车商品")
    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        cartService.removeItem(UserContext.getUserId(), id);
        return R.ok("已移除", null);
    }

    @DeleteMapping
    public R<Void> clear() {
        cartService.clear(UserContext.getUserId());
        return R.ok("购物车已清空", null);
    }
}

package com.xxgc.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxgc.mall.common.BizException;
import com.xxgc.mall.common.ResultCode;
import com.xxgc.mall.domain.entity.CartItem;
import com.xxgc.mall.domain.entity.Product;
import com.xxgc.mall.domain.entity.Shop;
import com.xxgc.mall.domain.mapper.CartItemMapper;
import com.xxgc.mall.domain.mapper.ProductMapper;
import com.xxgc.mall.domain.mapper.ShopMapper;
import com.xxgc.mall.domain.vo.CartVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 购物车。
 */
@Service
public class CartService extends ServiceImpl<CartItemMapper, CartItem> {

    @Resource
    private ProductMapper productMapper;

    @Resource
    private ShopMapper shopMapper;

    public List<CartVO> list(Long userId) {
        List<CartItem> items = list(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId).orderByDesc(CartItem::getCreateTime));
        if (items.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> productIds = items.stream().map(CartItem::getProductId).collect(Collectors.toList());
        Map<Long, Product> products = productMapper.selectBatchIds(productIds).stream()
                .collect(Collectors.toMap(Product::getId, p -> p));
        List<Long> shopIds = products.values().stream().map(Product::getShopId).distinct().collect(Collectors.toList());
        Map<Long, String> shopNames = shopMapper.selectBatchIds(shopIds).stream()
                .collect(Collectors.toMap(Shop::getId, Shop::getName));
        List<CartVO> result = new ArrayList<>();
        for (CartItem item : items) {
            Product p = products.get(item.getProductId());
            if (p == null) {
                continue;
            }
            CartVO vo = new CartVO();
            vo.setId(item.getId());
            vo.setProductId(p.getId());
            vo.setProductName(p.getName());
            vo.setMainImage(p.getMainImage());
            vo.setPrice(p.getPrice());
            vo.setStock(p.getStock());
            vo.setQuantity(item.getQuantity());
            vo.setChecked(item.getChecked());
            vo.setShopId(p.getShopId());
            vo.setShopName(shopNames.get(p.getShopId()));
            vo.setOrigin(p.getOrigin());
            vo.setUnit(p.getUnit());
            vo.setStatus(p.getStatus());
            vo.setSubtotal(p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            result.add(vo);
        }
        return result;
    }

    public void add(Long userId, Long productId, int quantity) {
        Product product = productMapper.selectById(productId);
        if (product == null || product.getStatus() != 1) {
            throw new BizException(ResultCode.PRODUCT_OFF_SALE);
        }
        CartItem exist = getOne(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId).eq(CartItem::getProductId, productId));
        if (exist != null) {
            exist.setQuantity(Math.min(exist.getQuantity() + quantity, product.getStock()));
            updateById(exist);
            return;
        }
        if (quantity > product.getStock()) {
            throw new BizException(ResultCode.STOCK_NOT_ENOUGH);
        }
        CartItem item = new CartItem();
        item.setUserId(userId);
        item.setProductId(productId);
        item.setQuantity(quantity);
        item.setChecked(1);
        save(item);
    }

    public void updateItem(Long userId, Long id, Integer quantity, Integer checked) {
        CartItem item = getById(id);
        if (item == null || !item.getUserId().equals(userId)) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        if (quantity != null) {
            item.setQuantity(Math.max(1, quantity));
        }
        if (checked != null) {
            item.setChecked(checked);
        }
        updateById(item);
    }

    public void removeItem(Long userId, Long id) {
        CartItem item = getById(id);
        if (item != null && item.getUserId().equals(userId)) {
            removeById(id);
        }
    }

    public void clear(Long userId) {
        remove(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
    }

    public List<CartItem> checkedItems(Long userId) {
        return list(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId).eq(CartItem::getChecked, 1));
    }

    public void removeChecked(Long userId) {
        remove(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId).eq(CartItem::getChecked, 1));
    }
}

package com.xxgc.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxgc.mall.domain.entity.Favorite;
import com.xxgc.mall.domain.entity.Product;
import com.xxgc.mall.domain.mapper.FavoriteMapper;
import com.xxgc.mall.domain.mapper.ProductMapper;
import com.xxgc.mall.domain.vo.ProductVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品收藏。
 *
 * @author 秦建业
 */
@Service
public class FavoriteService extends ServiceImpl<FavoriteMapper, Favorite> {

    @Resource
    private ProductMapper productMapper;

    @Resource
    private ProductService productService;

    public void add(Long userId, Long productId) {
        Favorite exist = getOne(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId).eq(Favorite::getProductId, productId));
        if (exist != null) {
            return;
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        save(favorite);
    }

    public void remove(Long userId, Long productId) {
        remove(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId).eq(Favorite::getProductId, productId));
    }

    public List<ProductVO> list(Long userId) {
        List<Favorite> favorites = list(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId).orderByDesc(Favorite::getCreateTime));
        if (favorites.isEmpty()) {
            return new ArrayList<>();
        }
        List<Product> products = productMapper.selectBatchIds(
                favorites.stream().map(Favorite::getProductId).collect(java.util.stream.Collectors.toList()));
        return productService.toVOList(products, userId);
    }
}

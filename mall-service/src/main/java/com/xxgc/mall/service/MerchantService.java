package com.xxgc.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxgc.mall.common.BizException;
import com.xxgc.mall.common.PageResult;
import com.xxgc.mall.common.ProductStatus;
import com.xxgc.mall.common.ResultCode;
import com.xxgc.mall.domain.dto.ProductSaveDTO;
import com.xxgc.mall.domain.entity.Orders;
import com.xxgc.mall.domain.entity.Product;
import com.xxgc.mall.domain.mapper.OrdersMapper;
import com.xxgc.mall.domain.mapper.ProductMapper;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商家工作台：商品维护与经营概览。
 *
 * @author 秦建业
 */
@Service
public class MerchantService extends ServiceImpl<ProductMapper, Product> {

    /** 新商品默认库存 */
    private static final int DEFAULT_STOCK = 0;

    /** 新商品默认计量单位 */
    private static final String DEFAULT_UNIT = "份";

    /** 默认不进入首页热销位 */
    private static final int NOT_HOT = 0;

    /** 默认标记为新品 */
    private static final int IS_NEW = 1;

    @Resource
    private ProductMapper productMapper;

    @Resource
    private OrdersMapper ordersMapper;

    public PageResult<Product> pageProducts(Long shopId, String keyword, Integer status,
                                            int pageNum, int pageSize) {
        LambdaQueryWrapper<Product> qw = new LambdaQueryWrapper<Product>()
                .eq(Product::getShopId, shopId).orderByDesc(Product::getCreateTime);
        if (StringUtils.hasText(keyword)) {
            qw.like(Product::getName, keyword);
        }
        if (status != null) {
            qw.eq(Product::getStatus, status);
        }
        Page<Product> page = productMapper.selectPage(new Page<>(pageNum, pageSize), qw);
        return new PageResult<>(page.getTotal(), page.getRecords());
    }

    @CacheEvict(cacheNames = {"catalog:categories", "catalog:banners", "catalog:product", "catalog:hot", "catalog:new"}, allEntries = true)
    public Product saveProduct(Long shopId, ProductSaveDTO dto) {
        Product product;
        if (dto.getId() != null) {
            product = productMapper.selectById(dto.getId());
            if (product == null || !product.getShopId().equals(shopId)) {
                throw new BizException(ResultCode.NOT_FOUND);
            }
        } else {
            product = new Product();
            product.setShopId(shopId);
            product.setStatus(ProductStatus.PENDING_AUDIT);
            product.setSales(0);
        }
        product.setCategoryId(dto.getCategoryId());
        product.setName(dto.getName());
        product.setSubtitle(dto.getSubtitle());
        product.setMainImage(dto.getMainImage());
        product.setDetailImages(dto.getDetailImages());
        product.setPrice(dto.getPrice());
        product.setOriginalPrice(dto.getOriginalPrice());
        product.setStock(dto.getStock() == null ? DEFAULT_STOCK : dto.getStock());
        product.setUnit(dto.getUnit() == null ? DEFAULT_UNIT : dto.getUnit());
        product.setOrigin(dto.getOrigin());
        product.setSpec(dto.getSpec());
        product.setDescription(dto.getDescription());
        product.setIsHot(dto.getIsHot() == null ? NOT_HOT : dto.getIsHot());
        product.setIsNew(dto.getIsNew() == null ? IS_NEW : dto.getIsNew());
        if (dto.getId() == null) {
            productMapper.insert(product);
        } else {
            if (product.getStatus() != null && product.getStatus() == ProductStatus.REJECTED) {
                product.setStatus(ProductStatus.PENDING_AUDIT);
                product.setRejectReason(null);
            }
            productMapper.updateById(product);
        }
        return product;
    }

    @CacheEvict(cacheNames = {"catalog:product", "catalog:hot", "catalog:new"}, allEntries = true)
    public void changeStatus(Long shopId, Long productId, Integer status) {
        Product product = productMapper.selectById(productId);
        if (product == null || !product.getShopId().equals(shopId)) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        product.setStatus(status);
        productMapper.updateById(product);
    }

    @CacheEvict(cacheNames = {"catalog:product", "catalog:hot", "catalog:new"}, allEntries = true)
    public void deleteProduct(Long shopId, Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null || !product.getShopId().equals(shopId)) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        productMapper.deleteById(productId);
    }

    public Map<String, Object> dashboard(Long shopId) {
        List<Product> products = productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(Product::getShopId, shopId));
        List<Orders> orders = ordersMapper.selectList(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getShopId, shopId));
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("productCount", products.size());
        result.put("onSaleCount", products.stream().filter(p -> p.getStatus() == 1).count());
        result.put("orderCount", orders.size());
        result.put("pendingShipCount", orders.stream().filter(o -> o.getStatus() == 1).count());
        result.put("refundCount", orders.stream().filter(o -> o.getStatus() == 5).count());
        result.put("totalSales", orders.stream()
                .filter(o -> o.getStatus() >= 1 && o.getStatus() <= 3 || o.getStatus() == 6)
                .map(Orders::getPayAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
        result.put("recentOrders", orders.stream()
                .sorted((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()))
                .limit(5).collect(Collectors.toList()));
        return result;
    }
}

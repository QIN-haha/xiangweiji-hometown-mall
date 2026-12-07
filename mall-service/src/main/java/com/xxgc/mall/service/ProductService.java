package com.xxgc.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxgc.mall.common.BizException;
import com.xxgc.mall.common.PageResult;
import com.xxgc.mall.common.ProductStatus;
import com.xxgc.mall.common.ResultCode;
import com.xxgc.mall.domain.entity.*;
import com.xxgc.mall.domain.mapper.*;
import com.xxgc.mall.domain.vo.ProductVO;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 商品浏览、分类、评价与收藏。
 *
 * @author 秦建业
 */
@Service
public class ProductService extends ServiceImpl<ProductMapper, Product> {

    /** 按销量倒序 */
    private static final String SORT_SALES = "sales";

    /** 按价格升序 */
    private static final String SORT_PRICE_ASC = "priceAsc";

    /** 按价格降序 */
    private static final String SORT_PRICE_DESC = "priceDesc";

    /** 按上架时间倒序 */
    private static final String SORT_NEWEST = "new";

    @Resource
    private ShopMapper shopMapper;

    @Resource
    private CategoryMapper categoryMapper;

    @Resource
    private ReviewMapper reviewMapper;

    @Resource
    private FavoriteMapper favoriteMapper;

    @Resource
    private BannerMapper bannerMapper;

    public PageResult<ProductVO> pageProducts(String keyword, Long categoryId, Long shopId,
                                              String sort, int pageNum, int pageSize, Long userId) {
        LambdaQueryWrapper<Product> qw = new LambdaQueryWrapper<>();
        qw.eq(Product::getStatus, ProductStatus.ON_SALE);
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(Product::getName, keyword)
                    .or().like(Product::getSubtitle, keyword)
                    .or().like(Product::getOrigin, keyword));
        }
        if (categoryId != null) {
            List<Long> ids = categoryAndChildren(categoryId);
            qw.in(Product::getCategoryId, ids);
        }
        if (shopId != null) {
            qw.eq(Product::getShopId, shopId);
        }
        if (SORT_SALES.equals(sort)) {
            qw.orderByDesc(Product::getSales);
        } else if (SORT_PRICE_ASC.equals(sort)) {
            qw.orderByAsc(Product::getPrice);
        } else if (SORT_PRICE_DESC.equals(sort)) {
            qw.orderByDesc(Product::getPrice);
        } else if (SORT_NEWEST.equals(sort)) {
            qw.orderByDesc(Product::getCreateTime);
        } else {
            qw.orderByDesc(Product::getIsHot).orderByDesc(Product::getSales);
        }
        Page<Product> page = page(new Page<>(pageNum, pageSize), qw);
        List<ProductVO> vos = toVOList(page.getRecords(), userId);
        return new PageResult<>(page.getTotal(), vos);
    }

    @Cacheable(cacheNames = "catalog:hot", key = "#limit", condition = "#userId == null")
    public List<ProductVO> hotProducts(int limit, Long userId) {
        List<Product> list = list(new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, ProductStatus.ON_SALE)
                .orderByDesc(Product::getIsHot).orderByDesc(Product::getSales)
                .last("LIMIT " + limit));
        return toVOList(list, userId);
    }

    @Cacheable(cacheNames = "catalog:new", key = "#limit", condition = "#userId == null")
    public List<ProductVO> newProducts(int limit, Long userId) {
        List<Product> list = list(new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, ProductStatus.ON_SALE)
                .orderByDesc(Product::getIsNew).orderByDesc(Product::getCreateTime)
                .last("LIMIT " + limit));
        return toVOList(list, userId);
    }

    @Cacheable(cacheNames = "catalog:product", key = "#id", condition = "#userId == null")
    public ProductVO detail(Long id, Long userId) {
        Product product = getById(id);
        if (product == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        if (product.getStatus() == null || product.getStatus() != 1) {
            throw new BizException(ResultCode.PRODUCT_OFF_SALE);
        }
        ProductVO vo = toVOList(Collections.singletonList(product), userId).get(0);
        List<Review> reviews = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .eq(Review::getProductId, id));
        if (!reviews.isEmpty()) {
            BigDecimal sum = reviews.stream().map(r -> BigDecimal.valueOf(r.getRating()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            vo.setRating(sum.divide(BigDecimal.valueOf(reviews.size()), 1, RoundingMode.HALF_UP));
            vo.setReviewCount(reviews.size());
        } else {
            vo.setRating(BigDecimal.ZERO);
            vo.setReviewCount(0);
        }
        return vo;
    }

    @Cacheable(cacheNames = "catalog:categories", key = "'all'")
    public List<Map<String, Object>> categoryTree() {
        List<Category> all = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, 1).orderByAsc(Category::getSort));
        List<Map<String, Object>> roots = new ArrayList<>();
        for (Category c : all) {
            if (c.getParentId() == null || c.getParentId() == 0) {
                Map<String, Object> node = new LinkedHashMap<>();
                node.put("id", c.getId());
                node.put("name", c.getName());
                node.put("icon", c.getIcon());
                node.put("children", new ArrayList<Map<String, Object>>());
                roots.add(node);
            }
        }
        for (Category c : all) {
            if (c.getParentId() != null && c.getParentId() != 0) {
                for (Map<String, Object> root : roots) {
                    if (root.get("id").equals(c.getParentId())) {
                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> children = (List<Map<String, Object>>) root.get("children");
                        Map<String, Object> node = new LinkedHashMap<>();
                        node.put("id", c.getId());
                        node.put("name", c.getName());
                        node.put("icon", c.getIcon());
                        children.add(node);
                    }
                }
            }
        }
        return roots;
    }

    public List<Category> allCategories() {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort));
    }

    @Cacheable(cacheNames = "catalog:banners", key = "'all'")
    public List<Banner> banners() {
        return bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .eq(Banner::getStatus, 1).orderByAsc(Banner::getSort));
    }

    public PageResult<Review> reviews(Long productId, int pageNum, int pageSize) {
        Page<Review> page = reviewMapper.selectPage(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<Review>().eq(Review::getProductId, productId)
                        .orderByDesc(Review::getCreateTime));
        return new PageResult<>(page.getTotal(), page.getRecords());
    }

    public List<Long> categoryAndChildren(Long categoryId) {
        List<Long> ids = new ArrayList<>();
        ids.add(categoryId);
        List<Category> children = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getParentId, categoryId));
        ids.addAll(children.stream().map(Category::getId).collect(Collectors.toList()));
        return ids;
    }

    public List<ProductVO> toVOList(List<Product> products, Long userId) {
        if (products.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> shopIds = products.stream().map(Product::getShopId).collect(Collectors.toSet());
        Map<Long, String> shopNames = shopMapper.selectBatchIds(shopIds).stream()
                .collect(Collectors.toMap(Shop::getId, Shop::getName));
        Set<Long> categoryIds = products.stream().map(Product::getCategoryId).collect(Collectors.toSet());
        Map<Long, String> categoryNames = categoryMapper.selectBatchIds(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
        Set<Long> favorites = new HashSet<>();
        if (userId != null) {
            List<Favorite> list = favoriteMapper.selectList(new LambdaQueryWrapper<Favorite>()
                    .eq(Favorite::getUserId, userId)
                    .in(Favorite::getProductId, products.stream().map(Product::getId).collect(Collectors.toList())));
            favorites.addAll(list.stream().map(Favorite::getProductId).collect(Collectors.toSet()));
        }
        List<ProductVO> result = new ArrayList<>(products.size());
        for (Product p : products) {
            ProductVO vo = new ProductVO();
            org.springframework.beans.BeanUtils.copyProperties(p, vo);
            vo.setShopName(shopNames.get(p.getShopId()));
            vo.setCategoryName(categoryNames.get(p.getCategoryId()));
            vo.setFavorite(favorites.contains(p.getId()));
            vo.setRating(BigDecimal.ZERO);
            vo.setReviewCount(0);
            result.add(vo);
        }
        return result;
    }
}

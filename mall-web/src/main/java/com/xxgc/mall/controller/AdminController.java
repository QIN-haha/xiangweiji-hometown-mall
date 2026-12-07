package com.xxgc.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xxgc.mall.common.BizException;
import com.xxgc.mall.common.PageResult;
import com.xxgc.mall.common.ApiResponse;
import com.xxgc.mall.common.UserContext;
import com.xxgc.mall.domain.dto.AuditDTO;
import com.xxgc.mall.domain.entity.AuditRecord;
import com.xxgc.mall.domain.entity.Banner;
import com.xxgc.mall.domain.entity.Category;
import com.xxgc.mall.domain.entity.Orders;
import com.xxgc.mall.domain.entity.Product;
import com.xxgc.mall.domain.entity.Shop;
import com.xxgc.mall.domain.entity.SysUser;
import com.xxgc.mall.domain.mapper.AuditRecordMapper;
import com.xxgc.mall.domain.mapper.BannerMapper;
import com.xxgc.mall.domain.mapper.CategoryMapper;
import com.xxgc.mall.domain.mapper.OrdersMapper;
import com.xxgc.mall.domain.mapper.ProductMapper;
import com.xxgc.mall.domain.mapper.ShopMapper;
import com.xxgc.mall.domain.mapper.SysUserMapper;
import com.xxgc.mall.domain.vo.OrderVO;
import com.xxgc.mall.domain.vo.ShopVO;
import com.xxgc.mall.service.OrderService;
import com.xxgc.mall.service.ShopService;
import com.xxgc.mall.web.OperationLog;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.util.StringUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 平台管理后台接口。
 *
 * @author 秦建业
 */
@Tag(name = "平台管理后台")
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    /** 经营趋势统计的天数 */
    private static final int TREND_DAYS = 7;

    @Resource
    private SysUserMapper userMapper;

    @Resource
    private ShopMapper shopMapper;

    @Resource
    private ProductMapper productMapper;

    @Resource
    private OrdersMapper ordersMapper;

    @Resource
    private CategoryMapper categoryMapper;

    @Resource
    private BannerMapper bannerMapper;

    @Resource
    private AuditRecordMapper auditRecordMapper;

    @Resource
    private ShopService shopService;

    @Resource
    private OrderService orderService;

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> dashboard() {
        List<SysUser> users = userMapper.selectList(null);
        List<Shop> shops = shopMapper.selectList(null);
        List<Product> products = productMapper.selectList(null);
        List<Orders> orders = ordersMapper.selectList(null);
        LocalDate today = LocalDate.now();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userCount", users.size());
        data.put("buyerCount", users.stream().filter(u -> "BUYER".equals(u.getRole())).count());
        data.put("shopCount", shops.size());
        data.put("pendingShopCount", shops.stream().filter(s -> s.getStatus() == 0).count());
        data.put("productCount", products.size());
        data.put("pendingProductCount", products.stream().filter(p -> p.getStatus() == 0).count());
        data.put("orderCount", orders.size());
        data.put("todayOrderCount", orders.stream()
                .filter(o -> o.getCreateTime() != null && o.getCreateTime().toLocalDate().equals(today)).count());
        BigDecimal totalSales = orders.stream()
                .filter(this::countableOrder)
                .map(Orders::getPayAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal todaySales = orders.stream()
                .filter(this::countableOrder)
                .filter(o -> o.getCreateTime() != null && o.getCreateTime().toLocalDate().equals(today))
                .map(Orders::getPayAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        data.put("totalSales", totalSales);
        data.put("todaySales", todaySales);

        Map<Long, String> categoryNames = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
        Map<String, BigDecimal> categorySales = new LinkedHashMap<>();
        for (Product p : products) {
            String name = categoryNames.getOrDefault(p.getCategoryId(), "其他");
            BigDecimal amount = p.getPrice().multiply(BigDecimal.valueOf(p.getSales() == null ? 0 : p.getSales()));
            categorySales.merge(name, amount, BigDecimal::add);
        }
        data.put("categorySales", categorySales.entrySet().stream()
                .map(e -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("name", e.getKey());
                    item.put("value", e.getValue());
                    return item;
                }).collect(Collectors.toList()));

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd");
        List<Map<String, Object>> trend = new ArrayList<>();
        for (int i = TREND_DAYS - 1; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            BigDecimal amount = orders.stream()
                    .filter(this::countableOrder)
                    .filter(o -> o.getCreateTime() != null && o.getCreateTime().toLocalDate().equals(day))
                    .map(Orders::getPayAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("date", day.format(fmt));
            item.put("value", amount);
            trend.add(item);
        }
        data.put("salesTrend", trend);
        data.put("recentOrders", orderService.allOrders(null, null, 1, 6).getRecords());
        return ApiResponse.ok(data);
    }

    @GetMapping("/shops")
    public ApiResponse<PageResult<ShopVO>> shops(@RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) Integer status,
                                       @RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "8") int pageSize) {
        return ApiResponse.ok(shopService.pageForAdmin(keyword, status, pageNum, pageSize));
    }

    @OperationLog("管理员审核店铺")
    @PostMapping("/shops/{id}/audit")
    public ApiResponse<Void> auditShop(@PathVariable Long id, @RequestBody AuditDTO dto) {
        shopService.audit(id, dto, UserContext.getUserId(), UserContext.getRealName());
        return ApiResponse.ok("审核完成", null);
    }

    @GetMapping("/products")
    public ApiResponse<PageResult<Product>> products(@RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) Integer status,
                                           @RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "8") int pageSize) {
        LambdaQueryWrapper<Product> qw = new LambdaQueryWrapper<Product>().orderByDesc(Product::getCreateTime);
        if (StringUtils.hasText(keyword)) {
            qw.like(Product::getName, keyword);
        }
        if (status != null) {
            qw.eq(Product::getStatus, status);
        }
        Page<Product> page = productMapper.selectPage(new Page<>(pageNum, pageSize), qw);
        return ApiResponse.ok(new PageResult<>(page.getTotal(), page.getRecords()));
    }

    @OperationLog("管理员审核商品")
    @PostMapping("/products/{id}/audit")
    @CacheEvict(cacheNames = {"catalog:product", "catalog:hot", "catalog:new"}, allEntries = true)
    public ApiResponse<Void> auditProduct(@PathVariable Long id, @RequestBody AuditDTO dto) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BizException("商品不存在");
        }
        boolean pass = Boolean.TRUE.equals(dto.getPass());
        product.setStatus(pass ? 1 : 3);
        product.setRejectReason(pass ? null : dto.getReason());
        productMapper.updateById(product);
        AuditRecord record = new AuditRecord();
        record.setTargetType("PRODUCT");
        record.setTargetId(product.getId());
        record.setTargetName(product.getName());
        record.setAuditorId(UserContext.getUserId());
        record.setAuditorName(UserContext.getRealName());
        record.setResult(pass ? 1 : 0);
        record.setRemark(dto.getReason());
        auditRecordMapper.insert(record);
        return ApiResponse.ok("审核完成", null);
    }

    @GetMapping("/users")
    public ApiResponse<PageResult<Map<String, Object>>> users(@RequestParam(required = false) String keyword,
                                                    @RequestParam(required = false) String role,
                                                    @RequestParam(defaultValue = "1") int pageNum,
                                                    @RequestParam(defaultValue = "10") int pageSize) {
        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<SysUser>().orderByDesc(SysUser::getCreateTime);
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(SysUser::getUsername, keyword)
                    .or().like(SysUser::getRealName, keyword)
                    .or().like(SysUser::getPhone, keyword));
        }
        if (StringUtils.hasText(role)) {
            qw.eq(SysUser::getRole, role);
        }
        Page<SysUser> page = userMapper.selectPage(new Page<>(pageNum, pageSize), qw);
        List<Map<String, Object>> records = page.getRecords().stream().map(user -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", user.getId());
            item.put("username", user.getUsername());
            item.put("realName", user.getRealName());
            item.put("nickname", user.getNickname());
            item.put("phone", user.getPhone());
            item.put("avatar", user.getAvatar());
            item.put("role", user.getRole());
            item.put("status", user.getStatus());
            item.put("createTime", user.getCreateTime());
            return item;
        }).collect(Collectors.toList());
        return ApiResponse.ok(new PageResult<>(page.getTotal(), records));
    }

    @PutMapping("/users/{id}/status")
    public ApiResponse<Void> userStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        if (id.equals(UserContext.getUserId())) {
            throw new BizException("不能禁用当前登录账号");
        }
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        user.setStatus(body.getOrDefault("status", 1));
        userMapper.updateById(user);
        return ApiResponse.ok("用户状态已更新", null);
    }

    @GetMapping("/orders")
    public ApiResponse<PageResult<OrderVO>> orders(@RequestParam(required = false) Integer status,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "8") int pageSize) {
        return ApiResponse.ok(orderService.allOrders(status, keyword, pageNum, pageSize));
    }

    @GetMapping("/orders/{id}")
    public ApiResponse<OrderVO> orderDetail(@PathVariable Long id) {
        return ApiResponse.ok(orderService.detail(id, UserContext.getUserId(), "ADMIN"));
    }

    @GetMapping("/categories")
    public ApiResponse<List<Category>> categories() {
        return ApiResponse.ok(categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .orderByAsc(Category::getSort)));
    }

    @PostMapping("/categories")
    @CacheEvict(cacheNames = "catalog:categories", allEntries = true)
    public ApiResponse<Category> createCategory(@RequestBody Category category) {
        category.setId(null);
        categoryMapper.insert(category);
        return ApiResponse.ok("分类已新增", category);
    }

    @PutMapping("/categories/{id}")
    @CacheEvict(cacheNames = "catalog:categories", allEntries = true)
    public ApiResponse<Category> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        categoryMapper.updateById(category);
        return ApiResponse.ok("分类已更新", category);
    }

    @DeleteMapping("/categories/{id}")
    @CacheEvict(cacheNames = "catalog:categories", allEntries = true)
    public ApiResponse<Void> deleteCategory(@PathVariable Long id) {
        Long count = productMapper.selectCount(new LambdaQueryWrapper<Product>()
                .eq(Product::getCategoryId, id));
        if (count > 0) {
            throw new BizException("该分类下还有商品，无法删除");
        }
        categoryMapper.deleteById(id);
        return ApiResponse.ok("分类已删除", null);
    }

    @GetMapping("/banners")
    public ApiResponse<List<Banner>> banners() {
        return ApiResponse.ok(bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .orderByAsc(Banner::getSort)));
    }

    @PostMapping("/banners")
    @CacheEvict(cacheNames = "catalog:banners", allEntries = true)
    public ApiResponse<Banner> createBanner(@RequestBody Banner banner) {
        banner.setId(null);
        bannerMapper.insert(banner);
        return ApiResponse.ok("轮播图已新增", banner);
    }

    @PutMapping("/banners/{id}")
    @CacheEvict(cacheNames = "catalog:banners", allEntries = true)
    public ApiResponse<Banner> updateBanner(@PathVariable Long id, @RequestBody Banner banner) {
        banner.setId(id);
        bannerMapper.updateById(banner);
        return ApiResponse.ok("轮播图已更新", banner);
    }

    @DeleteMapping("/banners/{id}")
    @CacheEvict(cacheNames = "catalog:banners", allEntries = true)
    public ApiResponse<Void> deleteBanner(@PathVariable Long id) {
        bannerMapper.deleteById(id);
        return ApiResponse.ok("轮播图已删除", null);
    }

    @GetMapping("/audits")
    public ApiResponse<PageResult<AuditRecord>> audits(@RequestParam(defaultValue = "1") int pageNum,
                                              @RequestParam(defaultValue = "10") int pageSize) {
        Page<AuditRecord> page = auditRecordMapper.selectPage(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<AuditRecord>().orderByDesc(AuditRecord::getCreateTime));
        return ApiResponse.ok(new PageResult<>(page.getTotal(), page.getRecords()));
    }

    private boolean countableOrder(Orders order) {
        return order.getStatus() != null && order.getStatus() >= 1 && order.getStatus() <= 3
                || order.getStatus() != null && order.getStatus() == 6;
    }
}

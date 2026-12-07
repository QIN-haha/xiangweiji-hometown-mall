package com.xxgc.mall.controller;

import com.xxgc.mall.common.PageResult;
import com.xxgc.mall.common.R;
import com.xxgc.mall.common.UserContext;
import com.xxgc.mall.domain.dto.ProductSaveDTO;
import com.xxgc.mall.domain.dto.ShipDTO;
import com.xxgc.mall.domain.dto.ShopApplyDTO;
import com.xxgc.mall.domain.entity.Category;
import com.xxgc.mall.domain.entity.Product;
import com.xxgc.mall.domain.entity.Shop;
import com.xxgc.mall.domain.vo.OrderVO;
import com.xxgc.mall.service.MerchantService;
import com.xxgc.mall.service.OrderService;
import com.xxgc.mall.service.ProductService;
import com.xxgc.mall.service.ShopService;
import com.xxgc.mall.web.OperationLog;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 商家工作台接口。
 */
@Tag(name = "商家工作台")
@RestController
@RequestMapping("/api/merchant")
public class MerchantController {

    @Resource
    private ShopService shopService;

    @Resource
    private MerchantService merchantService;

    @Resource
    private OrderService orderService;

    @Resource
    private ProductService productService;

    @PostMapping("/apply")
    public R<Shop> apply(@Valid @RequestBody ShopApplyDTO dto) {
        return R.ok("入驻申请已提交，请等待平台审核", shopService.apply(UserContext.getUserId(), dto));
    }

    @GetMapping("/shop")
    public R<Shop> myShop() {
        return R.ok(shopService.myShop(UserContext.getUserId()));
    }

    @PutMapping("/shop")
    public R<Shop> updateShop(@Valid @RequestBody ShopApplyDTO dto) {
        return R.ok("店铺资料已更新", shopService.updateMine(UserContext.getUserId(), dto));
    }

    @GetMapping("/dashboard")
    public R<Map<String, Object>> dashboard() {
        Shop shop = shopService.requireApprovedShop(UserContext.getUserId());
        return R.ok(merchantService.dashboard(shop.getId()));
    }

    @GetMapping("/products")
    public R<PageResult<Product>> products(@RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) Integer status,
                                           @RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "8") int pageSize) {
        Shop shop = shopService.requireApprovedShop(UserContext.getUserId());
        return R.ok(merchantService.pageProducts(shop.getId(), keyword, status, pageNum, pageSize));
    }

    @OperationLog("商家发布或更新商品")
    @PostMapping("/products")
    public R<Product> createProduct(@Valid @RequestBody ProductSaveDTO dto) {
        Shop shop = shopService.requireApprovedShop(UserContext.getUserId());
        return R.ok("商品已提交，等待平台审核", merchantService.saveProduct(shop.getId(), dto));
    }

    @OperationLog("商家修改商品")
    @PutMapping("/products/{id}")
    public R<Product> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductSaveDTO dto) {
        Shop shop = shopService.requireApprovedShop(UserContext.getUserId());
        dto.setId(id);
        return R.ok("商品已更新", merchantService.saveProduct(shop.getId(), dto));
    }

    @PutMapping("/products/{id}/status")
    public R<Void> productStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Shop shop = shopService.requireApprovedShop(UserContext.getUserId());
        merchantService.changeStatus(shop.getId(), id, body.get("status"));
        return R.ok("商品状态已更新", null);
    }

    @DeleteMapping("/products/{id}")
    public R<Void> deleteProduct(@PathVariable Long id) {
        Shop shop = shopService.requireApprovedShop(UserContext.getUserId());
        merchantService.deleteProduct(shop.getId(), id);
        return R.ok("商品已删除", null);
    }

    @GetMapping("/categories")
    public R<List<Category>> categories() {
        return R.ok(productService.allCategories());
    }

    @GetMapping("/orders")
    public R<PageResult<OrderVO>> orders(@RequestParam(required = false) Integer status,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "8") int pageSize) {
        Shop shop = shopService.requireApprovedShop(UserContext.getUserId());
        return R.ok(orderService.shopOrders(shop.getId(), status, keyword, pageNum, pageSize));
    }

    @GetMapping("/orders/{id}")
    public R<OrderVO> orderDetail(@PathVariable Long id) {
        return R.ok(orderService.detail(id, UserContext.getUserId(), "MERCHANT"));
    }

    @PostMapping("/orders/{id}/ship")
    public R<Void> ship(@PathVariable Long id, @Valid @RequestBody ShipDTO dto) {
        Shop shop = shopService.requireApprovedShop(UserContext.getUserId());
        orderService.ship(id, shop.getId(), dto.getCompany(), dto.getTrackingNo());
        return R.ok("发货成功", null);
    }

    @PostMapping("/orders/{id}/refund/approve")
    public R<Void> approveRefund(@PathVariable Long id) {
        Shop shop = shopService.requireApprovedShop(UserContext.getUserId());
        orderService.approveRefund(id, shop.getId());
        return R.ok("退款已同意", null);
    }

    @PostMapping("/orders/{id}/refund/reject")
    public R<Void> rejectRefund(@PathVariable Long id) {
        Shop shop = shopService.requireApprovedShop(UserContext.getUserId());
        orderService.rejectRefund(id, shop.getId());
        return R.ok("退款申请已驳回", null);
    }
}

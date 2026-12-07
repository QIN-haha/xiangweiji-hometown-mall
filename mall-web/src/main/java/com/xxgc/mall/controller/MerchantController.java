package com.xxgc.mall.controller;

import com.xxgc.mall.common.PageResult;
import com.xxgc.mall.common.ApiResponse;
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
 *
 * @author 秦建业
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
    public ApiResponse<Shop> apply(@Valid @RequestBody ShopApplyDTO dto) {
        return ApiResponse.ok("入驻申请已提交，请等待平台审核", shopService.apply(UserContext.getUserId(), dto));
    }

    @GetMapping("/shop")
    public ApiResponse<Shop> myShop() {
        return ApiResponse.ok(shopService.myShop(UserContext.getUserId()));
    }

    @PutMapping("/shop")
    public ApiResponse<Shop> updateShop(@Valid @RequestBody ShopApplyDTO dto) {
        return ApiResponse.ok("店铺资料已更新", shopService.updateMine(UserContext.getUserId(), dto));
    }

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> dashboard() {
        Shop shop = shopService.requireApprovedShop(UserContext.getUserId());
        return ApiResponse.ok(merchantService.dashboard(shop.getId()));
    }

    @GetMapping("/products")
    public ApiResponse<PageResult<Product>> products(@RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) Integer status,
                                           @RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "8") int pageSize) {
        Shop shop = shopService.requireApprovedShop(UserContext.getUserId());
        return ApiResponse.ok(merchantService.pageProducts(shop.getId(), keyword, status, pageNum, pageSize));
    }

    @OperationLog("商家发布或更新商品")
    @PostMapping("/products")
    public ApiResponse<Product> createProduct(@Valid @RequestBody ProductSaveDTO dto) {
        Shop shop = shopService.requireApprovedShop(UserContext.getUserId());
        return ApiResponse.ok("商品已提交，等待平台审核", merchantService.saveProduct(shop.getId(), dto));
    }

    @OperationLog("商家修改商品")
    @PutMapping("/products/{id}")
    public ApiResponse<Product> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductSaveDTO dto) {
        Shop shop = shopService.requireApprovedShop(UserContext.getUserId());
        dto.setId(id);
        return ApiResponse.ok("商品已更新", merchantService.saveProduct(shop.getId(), dto));
    }

    @PutMapping("/products/{id}/status")
    public ApiResponse<Void> productStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Shop shop = shopService.requireApprovedShop(UserContext.getUserId());
        merchantService.changeStatus(shop.getId(), id, body.get("status"));
        return ApiResponse.ok("商品状态已更新", null);
    }

    @DeleteMapping("/products/{id}")
    public ApiResponse<Void> deleteProduct(@PathVariable Long id) {
        Shop shop = shopService.requireApprovedShop(UserContext.getUserId());
        merchantService.deleteProduct(shop.getId(), id);
        return ApiResponse.ok("商品已删除", null);
    }

    @GetMapping("/categories")
    public ApiResponse<List<Category>> categories() {
        return ApiResponse.ok(productService.allCategories());
    }

    @GetMapping("/orders")
    public ApiResponse<PageResult<OrderVO>> orders(@RequestParam(required = false) Integer status,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "8") int pageSize) {
        Shop shop = shopService.requireApprovedShop(UserContext.getUserId());
        return ApiResponse.ok(orderService.shopOrders(shop.getId(), status, keyword, pageNum, pageSize));
    }

    @GetMapping("/orders/{id}")
    public ApiResponse<OrderVO> orderDetail(@PathVariable Long id) {
        return ApiResponse.ok(orderService.detail(id, UserContext.getUserId(), "MERCHANT"));
    }

    @PostMapping("/orders/{id}/ship")
    public ApiResponse<Void> ship(@PathVariable Long id, @Valid @RequestBody ShipDTO dto) {
        Shop shop = shopService.requireApprovedShop(UserContext.getUserId());
        orderService.ship(id, shop.getId(), dto.getCompany(), dto.getTrackingNo());
        return ApiResponse.ok("发货成功", null);
    }

    @PostMapping("/orders/{id}/refund/approve")
    public ApiResponse<Void> approveRefund(@PathVariable Long id) {
        Shop shop = shopService.requireApprovedShop(UserContext.getUserId());
        orderService.approveRefund(id, shop.getId());
        return ApiResponse.ok("退款已同意", null);
    }

    @PostMapping("/orders/{id}/refund/reject")
    public ApiResponse<Void> rejectRefund(@PathVariable Long id) {
        Shop shop = shopService.requireApprovedShop(UserContext.getUserId());
        orderService.rejectRefund(id, shop.getId());
        return ApiResponse.ok("退款申请已驳回", null);
    }
}

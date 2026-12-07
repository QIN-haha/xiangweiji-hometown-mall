package com.xxgc.mall.controller;

import com.xxgc.mall.common.PageResult;
import com.xxgc.mall.common.ApiResponse;
import com.xxgc.mall.common.UserContext;
import com.xxgc.mall.domain.dto.OrderCreateDTO;
import com.xxgc.mall.domain.vo.OrderVO;
import com.xxgc.mall.service.OrderService;
import com.xxgc.mall.web.OperationLog;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 买家订单接口。
 *
 * @author 秦建业
 */
@Tag(name = "订单")
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Resource
    private OrderService orderService;

    @OperationLog("创建订单")
    @PostMapping
    public ApiResponse<List<Long>> create(@Valid @RequestBody OrderCreateDTO dto) {
        return ApiResponse.ok("下单成功", orderService.create(UserContext.getUserId(), dto));
    }

    @GetMapping
    public ApiResponse<PageResult<OrderVO>> myOrders(@RequestParam(required = false) Integer status,
                                           @RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "6") int pageSize) {
        return ApiResponse.ok(orderService.myOrders(UserContext.getUserId(), status, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderVO> detail(@PathVariable Long id) {
        return ApiResponse.ok(orderService.detail(id, UserContext.getUserId(), UserContext.getRole()));
    }

    @OperationLog("订单支付")
    @PostMapping("/{id}/pay")
    public ApiResponse<Void> pay(@PathVariable Long id) {
        orderService.pay(id, UserContext.getUserId());
        return ApiResponse.ok("支付成功", null);
    }

    @OperationLog("取消订单")
    @PostMapping("/{id}/cancel")
    public ApiResponse<Void> cancel(@PathVariable Long id) {
        orderService.cancel(id, UserContext.getUserId());
        return ApiResponse.ok("订单已取消", null);
    }

    @PostMapping("/{id}/confirm")
    public ApiResponse<Void> confirm(@PathVariable Long id) {
        orderService.confirm(id, UserContext.getUserId());
        return ApiResponse.ok("已确认收货", null);
    }

    @PostMapping("/{id}/refund")
    public ApiResponse<Void> refund(@PathVariable Long id) {
        orderService.requestRefund(id, UserContext.getUserId());
        return ApiResponse.ok("退款申请已提交", null);
    }
}

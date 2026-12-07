package com.xxgc.mall.controller;

import com.xxgc.mall.common.PageResult;
import com.xxgc.mall.common.R;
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
 */
@Tag(name = "订单")
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Resource
    private OrderService orderService;

    @OperationLog("创建订单")
    @PostMapping
    public R<List<Long>> create(@Valid @RequestBody OrderCreateDTO dto) {
        return R.ok("下单成功", orderService.create(UserContext.getUserId(), dto));
    }

    @GetMapping
    public R<PageResult<OrderVO>> myOrders(@RequestParam(required = false) Integer status,
                                           @RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "6") int pageSize) {
        return R.ok(orderService.myOrders(UserContext.getUserId(), status, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public R<OrderVO> detail(@PathVariable Long id) {
        return R.ok(orderService.detail(id, UserContext.getUserId(), UserContext.getRole()));
    }

    @OperationLog("订单支付")
    @PostMapping("/{id}/pay")
    public R<Void> pay(@PathVariable Long id) {
        orderService.pay(id, UserContext.getUserId());
        return R.ok("支付成功", null);
    }

    @OperationLog("取消订单")
    @PostMapping("/{id}/cancel")
    public R<Void> cancel(@PathVariable Long id) {
        orderService.cancel(id, UserContext.getUserId());
        return R.ok("订单已取消", null);
    }

    @PostMapping("/{id}/confirm")
    public R<Void> confirm(@PathVariable Long id) {
        orderService.confirm(id, UserContext.getUserId());
        return R.ok("已确认收货", null);
    }

    @PostMapping("/{id}/refund")
    public R<Void> refund(@PathVariable Long id) {
        orderService.requestRefund(id, UserContext.getUserId());
        return R.ok("退款申请已提交", null);
    }
}

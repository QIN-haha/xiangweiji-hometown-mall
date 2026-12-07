package com.xxgc.mall.domain.vo;

import com.xxgc.mall.domain.entity.Logistics;
import com.xxgc.mall.domain.entity.OrderItem;
import com.xxgc.mall.domain.entity.Orders;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 订单列表与详情的展示对象
 *
 * @author 秦建业
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrderVO extends Orders {

    private String shopName;
    private String buyerName;
    private List<OrderItem> items;
    private Logistics logistics;
}

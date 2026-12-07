package com.xxgc.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxgc.mall.common.BizException;
import com.xxgc.mall.common.OrderStatus;
import com.xxgc.mall.common.PageResult;
import com.xxgc.mall.common.ProductStatus;
import com.xxgc.mall.common.ResultCode;
import com.xxgc.mall.common.RoleConst;
import com.xxgc.mall.domain.dto.OrderCreateDTO;
import com.xxgc.mall.domain.entity.*;
import com.xxgc.mall.domain.mapper.*;
import com.xxgc.mall.domain.vo.OrderVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * 订单主流程：下单、支付、取消、发货、收货、退款。
 *
 * @author 秦建业
 */
@Service
public class OrderService extends ServiceImpl<OrdersMapper, Orders> {

    private static final BigDecimal FREE_FREIGHT_THRESHOLD = new BigDecimal("99");
    private static final BigDecimal STANDARD_FREIGHT = new BigDecimal("8.00");
    private static final int NOT_REVIEWED = 0;
    private static final int PAYMENT_STATUS_SUCCESS = 1;
    private static final int RANDOM_MIN = 1000;
    private static final int RANDOM_BOUND = 10000;
    private static final String MOCK_PAY_TYPE = "MOCK";
    private static final String LOGISTICS_IN_TRANSIT = "运输中";
    private static final int MAX_PURCHASE_PER_ORDER = 20;

    @Resource
    private OrderItemMapper orderItemMapper;

    @Resource
    private ProductMapper productMapper;

    @Resource
    private ShopMapper shopMapper;

    @Resource
    private AddressMapper addressMapper;

    @Resource
    private PaymentRecordMapper paymentRecordMapper;

    @Resource
    private LogisticsMapper logisticsMapper;

    @Resource
    private CartService cartService;

    @Resource
    private SysUserMapper userMapper;

    /**
     * 按店铺拆单，下单即扣库存。返回新订单 ID 列表。
     */
    @Transactional(rollbackFor = Exception.class)
    public List<Long> create(Long userId, OrderCreateDTO dto) {
        Address address = requireAddress(userId, dto.getAddressId());
        List<OrderCreateDTO.Item> items = resolveOrderItems(userId, dto);
        if (items.isEmpty()) {
            throw new BizException(ResultCode.CART_EMPTY);
        }
        Map<Long, Product> products = validateOrderItems(items);
        Map<Long, List<OrderCreateDTO.Item>> byShop = items.stream()
                .collect(Collectors.groupingBy(i -> products.get(i.getProductId()).getShopId(), LinkedHashMap::new, Collectors.toList()));
        String addressText = String.join("", nullSafe(address.getProvince()), nullSafe(address.getCity()),
                nullSafe(address.getDistrict()), nullSafe(address.getDetail()));
        List<Long> orderIds = new ArrayList<>(byShop.size());
        for (Map.Entry<Long, List<OrderCreateDTO.Item>> entry : byShop.entrySet()) {
            orderIds.add(createShopOrder(userId, address, addressText, dto.getRemark(),
                    entry.getKey(), entry.getValue(), products));
        }
        if (Boolean.TRUE.equals(dto.getFromCart())) {
            cartService.removeChecked(userId);
        }
        return orderIds;
    }

    private Address requireAddress(Long userId, Long addressId) {
        Address address = addressMapper.selectById(addressId);
        if (address == null || !userId.equals(address.getUserId())) {
            throw new BizException(ResultCode.ADDRESS_REQUIRED);
        }
        return address;
    }

    private List<OrderCreateDTO.Item> resolveOrderItems(Long userId, OrderCreateDTO dto) {
        if (Boolean.TRUE.equals(dto.getFromCart())) {
            List<OrderCreateDTO.Item> items = new ArrayList<>();
            for (CartItem cartItem : cartService.checkedItems(userId)) {
                OrderCreateDTO.Item item = new OrderCreateDTO.Item();
                item.setProductId(cartItem.getProductId());
                item.setQuantity(cartItem.getQuantity());
                items.add(item);
            }
            return items;
        }
        if (dto.getItems() == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(dto.getItems());
    }

    private Map<Long, Product> validateOrderItems(List<OrderCreateDTO.Item> items) {
        Map<Long, Product> products = new HashMap<>(Math.max(1, items.size()));
        for (OrderCreateDTO.Item item : items) {
            Product product = productMapper.selectById(item.getProductId());
            if (product == null || product.getStatus() == null
                    || product.getStatus() != ProductStatus.ON_SALE) {
                throw new BizException(ResultCode.PRODUCT_OFF_SALE);
            }
            if (item.getQuantity() == null || item.getQuantity() < 1) {
                throw new BizException("商品数量不正确");
            }
            if (item.getQuantity() > MAX_PURCHASE_PER_ORDER) {
                throw new BizException(ResultCode.PURCHASE_LIMIT);
            }
            int stock = product.getStock() == null ? 0 : product.getStock();
            if (stock < item.getQuantity()) {
                throw new BizException(product.getName() + " 库存不足");
            }
            products.put(product.getId(), product);
        }
        return products;
    }

    private Long createShopOrder(Long userId, Address address, String addressText, String remark,
                                 Long shopId, List<OrderCreateDTO.Item> items,
                                 Map<Long, Product> products) {
        BigDecimal total = calculateTotal(items, products);
        BigDecimal freight = total.compareTo(FREE_FREIGHT_THRESHOLD) >= 0
                ? BigDecimal.ZERO : STANDARD_FREIGHT;
        Orders order = new Orders();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setShopId(shopId);
        order.setTotalAmount(total);
        order.setFreight(freight);
        order.setPayAmount(total.add(freight));
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getPhone());
        order.setReceiverAddress(addressText);
        order.setRemark(remark);
        save(order);
        for (OrderCreateDTO.Item item : items) {
            saveOrderItem(order.getId(), item, products.get(item.getProductId()));
        }
        return order.getId();
    }

    private BigDecimal calculateTotal(List<OrderCreateDTO.Item> items, Map<Long, Product> products) {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderCreateDTO.Item item : items) {
            Product product = products.get(item.getProductId());
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        return total;
    }

    private void saveOrderItem(Long orderId, OrderCreateDTO.Item item, Product product) {
        int changed = productMapper.deductStock(product.getId(), item.getQuantity());
        if (changed == 0) {
            throw new BizException(ResultCode.STOCK_NOT_ENOUGH);
        }
        OrderItem orderItem = new OrderItem();
        orderItem.setOrderId(orderId);
        orderItem.setProductId(product.getId());
        orderItem.setProductName(product.getName());
        orderItem.setProductImage(product.getMainImage());
        orderItem.setPrice(product.getPrice());
        orderItem.setQuantity(item.getQuantity());
        orderItem.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        orderItem.setReviewed(NOT_REVIEWED);
        orderItemMapper.insert(orderItem);
    }

    public PageResult<OrderVO> myOrders(Long userId, Integer status, int pageNum, int pageSize) {
        LambdaQueryWrapper<Orders> qw = new LambdaQueryWrapper<Orders>()
                .eq(Orders::getUserId, userId).orderByDesc(Orders::getCreateTime);
        if (status != null) {
            qw.eq(Orders::getStatus, status);
        }
        Page<Orders> page = page(new Page<>(pageNum, pageSize), qw);
        return new PageResult<>(page.getTotal(), toVOList(page.getRecords()));
    }

    public PageResult<OrderVO> shopOrders(Long shopId, Integer status, String keyword, int pageNum, int pageSize) {
        LambdaQueryWrapper<Orders> qw = new LambdaQueryWrapper<Orders>()
                .eq(Orders::getShopId, shopId).orderByDesc(Orders::getCreateTime);
        if (status != null) {
            qw.eq(Orders::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            qw.like(Orders::getOrderNo, keyword);
        }
        Page<Orders> page = page(new Page<>(pageNum, pageSize), qw);
        return new PageResult<>(page.getTotal(), toVOList(page.getRecords()));
    }

    public PageResult<OrderVO> allOrders(Integer status, String keyword, int pageNum, int pageSize) {
        LambdaQueryWrapper<Orders> qw = new LambdaQueryWrapper<Orders>().orderByDesc(Orders::getCreateTime);
        if (status != null) {
            qw.eq(Orders::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(Orders::getOrderNo, keyword)
                    .or().like(Orders::getReceiverName, keyword)
                    .or().like(Orders::getReceiverPhone, keyword));
        }
        Page<Orders> page = page(new Page<>(pageNum, pageSize), qw);
        return new PageResult<>(page.getTotal(), toVOList(page.getRecords()));
    }

    public OrderVO detail(Long orderId, Long userId, String role) {
        Orders order = getById(orderId);
        if (order == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        boolean admin = RoleConst.ADMIN.equals(role);
        boolean buyer = order.getUserId().equals(userId);
        boolean merchant = RoleConst.MERCHANT.equals(role) && ownsShop(order.getShopId(), userId);
        if (!admin && !buyer && !merchant) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        return toVOList(Collections.singletonList(order)).get(0);
    }

    @Transactional(rollbackFor = Exception.class)
    public void pay(Long orderId, Long userId) {
        Orders order = requireOwnOrder(orderId, userId);
        if (order.getStatus() == null || order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR);
        }
        order.setStatus(OrderStatus.PAID);
        order.setPayTime(LocalDateTime.now());
        updateById(order);

        PaymentRecord record = new PaymentRecord();
        record.setOrderId(order.getId());
        record.setOrderNo(order.getOrderNo());
        record.setPayNo("PAY" + System.currentTimeMillis()
                + ThreadLocalRandom.current().nextInt(RANDOM_MIN, RANDOM_BOUND));
        record.setAmount(order.getPayAmount());
        record.setPayType(MOCK_PAY_TYPE);
        record.setStatus(PAYMENT_STATUS_SUCCESS);
        record.setPayTime(LocalDateTime.now());
        paymentRecordMapper.insert(record);
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long orderId, Long userId) {
        Orders order = requireOwnOrder(orderId, userId);
        if (order.getStatus() == null || order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR);
        }
        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelTime(LocalDateTime.now());
        updateById(order);
        restoreStock(orderId);
    }

    public void confirm(Long orderId, Long userId) {
        Orders order = requireOwnOrder(orderId, userId);
        if (order.getStatus() == null || order.getStatus() != OrderStatus.SHIPPED) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR);
        }
        order.setStatus(OrderStatus.FINISHED);
        order.setFinishTime(LocalDateTime.now());
        updateById(order);
    }

    public void requestRefund(Long orderId, Long userId) {
        Orders order = requireOwnOrder(orderId, userId);
        if (!isRefundable(order.getStatus())) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR);
        }
        order.setStatus(OrderStatus.REFUNDING);
        updateById(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void approveRefund(Long orderId, Long shopId) {
        Orders order = getById(orderId);
        if (order == null || order.getStatus() == null
                || order.getStatus() != OrderStatus.REFUNDING) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR);
        }
        if (shopId != null && !order.getShopId().equals(shopId)) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        boolean shipped = logisticsMapper.selectCount(new LambdaQueryWrapper<Logistics>()
                .eq(Logistics::getOrderId, orderId)) > 0;
        order.setStatus(OrderStatus.REFUNDED);
        updateById(order);
        if (!shipped) {
            restoreStock(orderId);
        }
    }

    public void rejectRefund(Long orderId, Long shopId) {
        Orders order = getById(orderId);
        if (order == null || order.getStatus() == null
                || order.getStatus() != OrderStatus.REFUNDING) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR);
        }
        if (shopId != null && !order.getShopId().equals(shopId)) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        boolean shipped = logisticsMapper.selectCount(new LambdaQueryWrapper<Logistics>()
                .eq(Logistics::getOrderId, orderId)) > 0;
        order.setStatus(shipped ? OrderStatus.SHIPPED : OrderStatus.PAID);
        updateById(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void ship(Long orderId, Long shopId, String company, String trackingNo) {
        Orders order = getById(orderId);
        if (order == null || !order.getShopId().equals(shopId)) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        if (order.getStatus() == null || order.getStatus() != OrderStatus.PAID) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR);
        }
        order.setStatus(OrderStatus.SHIPPED);
        order.setShipTime(LocalDateTime.now());
        updateById(order);
        Logistics logistics = new Logistics();
        logistics.setOrderId(orderId);
        logistics.setCompany(company);
        logistics.setTrackingNo(trackingNo);
        logistics.setStatus(LOGISTICS_IN_TRANSIT);
        logisticsMapper.insert(logistics);
    }

    public List<OrderVO> toVOList(List<Orders> orders) {
        if (orders.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> ids = orders.stream().map(Orders::getId).collect(Collectors.toList());
        Map<Long, List<OrderItem>> itemsByOrder = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                        .in(OrderItem::getOrderId, ids)).stream()
                .collect(Collectors.groupingBy(OrderItem::getOrderId));
        Map<Long, Shop> shops = shopMapper.selectBatchIds(
                        orders.stream().map(Orders::getShopId).collect(Collectors.toSet())).stream()
                .collect(Collectors.toMap(Shop::getId, s -> s));
        Map<Long, SysUser> users = userMapper.selectBatchIds(
                        orders.stream().map(Orders::getUserId).collect(Collectors.toSet())).stream()
                .collect(Collectors.toMap(SysUser::getId, u -> u));
        Map<Long, Logistics> logisticsMap = logisticsMapper.selectList(new LambdaQueryWrapper<Logistics>()
                        .in(Logistics::getOrderId, ids)).stream()
                .collect(Collectors.toMap(Logistics::getOrderId, l -> l, (a, b) -> a));
        List<OrderVO> result = new ArrayList<>();
        for (Orders o : orders) {
            OrderVO vo = new OrderVO();
            org.springframework.beans.BeanUtils.copyProperties(o, vo);
            Shop shop = shops.get(o.getShopId());
            vo.setShopName(shop == null ? "" : shop.getName());
            SysUser buyer = users.get(o.getUserId());
            vo.setBuyerName(buyer == null ? "" : buyer.getRealName());
            vo.setItems(itemsByOrder.getOrDefault(o.getId(), new ArrayList<>()));
            vo.setLogistics(logisticsMap.get(o.getId()));
            result.add(vo);
        }
        return result;
    }

    private void restoreStock(Long orderId) {
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            productMapper.restoreStock(item.getProductId(), item.getQuantity());
        }
    }

    private Orders requireOwnOrder(Long orderId, Long userId) {
        Orders order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        return order;
    }

    private boolean ownsShop(Long shopId, Long userId) {
        Shop shop = shopMapper.selectById(shopId);
        return shop != null && shop.getUserId().equals(userId);
    }

    private boolean isRefundable(Integer status) {
        if (status == null) {
            return false;
        }
        switch (status) {
            case OrderStatus.PAID:
            case OrderStatus.SHIPPED:
            case OrderStatus.FINISHED:
                return true;
            default:
                return false;
        }
    }

    private String generateOrderNo() {
        return "XW" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + ThreadLocalRandom.current().nextInt(RANDOM_MIN, RANDOM_BOUND);
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }
}

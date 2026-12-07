package com.xxgc.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxgc.mall.common.BizException;
import com.xxgc.mall.common.PageResult;
import com.xxgc.mall.common.ResultCode;
import com.xxgc.mall.common.RoleConst;
import com.xxgc.mall.domain.dto.AuditDTO;
import com.xxgc.mall.domain.dto.ShopApplyDTO;
import com.xxgc.mall.domain.entity.AuditRecord;
import com.xxgc.mall.domain.entity.Orders;
import com.xxgc.mall.domain.entity.Product;
import com.xxgc.mall.domain.entity.Shop;
import com.xxgc.mall.domain.entity.SysUser;
import com.xxgc.mall.domain.mapper.AuditRecordMapper;
import com.xxgc.mall.domain.mapper.OrdersMapper;
import com.xxgc.mall.domain.mapper.ProductMapper;
import com.xxgc.mall.domain.mapper.ShopMapper;
import com.xxgc.mall.domain.mapper.SysUserMapper;
import com.xxgc.mall.domain.vo.ShopVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 店铺入驻、资料维护与平台审核。
 *
 * @author 秦建业
 */
@Service
public class ShopService extends ServiceImpl<ShopMapper, Shop> {

    @Resource
    private SysUserMapper userMapper;

    @Resource
    private ProductMapper productMapper;

    @Resource
    private OrdersMapper ordersMapper;

    @Resource
    private AuditRecordMapper auditRecordMapper;

    public Shop myShop(Long userId) {
        return getOne(new LambdaQueryWrapper<Shop>().eq(Shop::getUserId, userId));
    }

    public Shop requireApprovedShop(Long userId) {
        Shop shop = myShop(userId);
        if (shop == null) {
            throw new BizException("请先提交店铺入驻申请");
        }
        if (shop.getStatus() != 1) {
            throw new BizException(ResultCode.SHOP_NOT_APPROVED);
        }
        return shop;
    }

    public Shop apply(Long userId, ShopApplyDTO dto) {
        if (myShop(userId) != null) {
            throw new BizException(ResultCode.SHOP_EXISTS);
        }
        Shop shop = new Shop();
        copy(dto, shop);
        shop.setUserId(userId);
        shop.setStatus(0);
        shop.setRating(new BigDecimal("5.0"));
        shop.setSalesCount(0);
        shop.setLogo("/images/shop-default.jpg");
        save(shop);
        return shop;
    }

    public Shop updateMine(Long userId, ShopApplyDTO dto) {
        Shop shop = myShop(userId);
        if (shop == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        copy(dto, shop);
        updateById(shop);
        return shop;
    }

    public PageResult<ShopVO> pageForAdmin(String keyword, Integer status, int pageNum, int pageSize) {
        LambdaQueryWrapper<Shop> qw = new LambdaQueryWrapper<Shop>().orderByDesc(Shop::getCreateTime);
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(Shop::getName, keyword)
                    .or().like(Shop::getCity, keyword)
                    .or().like(Shop::getContactName, keyword));
        }
        if (status != null) {
            qw.eq(Shop::getStatus, status);
        }
        Page<Shop> page = page(new Page<>(pageNum, pageSize), qw);
        return new PageResult<>(page.getTotal(), toVOList(page.getRecords()));
    }

    public ShopVO detail(Long shopId) {
        Shop shop = getById(shopId);
        if (shop == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        return toVOList(java.util.Collections.singletonList(shop)).get(0);
    }

    public List<ShopVO> approvedShops(int limit) {
        List<Shop> shops = list(new LambdaQueryWrapper<Shop>()
                .eq(Shop::getStatus, 1).orderByDesc(Shop::getSalesCount)
                .last("LIMIT " + limit));
        return toVOList(shops);
    }

    @Transactional(rollbackFor = Exception.class)
    public void audit(Long shopId, AuditDTO dto, Long adminId, String adminName) {
        Shop shop = getById(shopId);
        if (shop == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        if (shop.getStatus() != 0) {
            throw new BizException("该店铺不在待审核状态");
        }
        boolean pass = Boolean.TRUE.equals(dto.getPass());
        shop.setStatus(pass ? 1 : 2);
        shop.setRejectReason(pass ? null : dto.getReason());
        updateById(shop);
        if (pass) {
            SysUser user = userMapper.selectById(shop.getUserId());
            if (user != null) {
                user.setRole(RoleConst.MERCHANT);
                userMapper.updateById(user);
            }
        }
        AuditRecord record = new AuditRecord();
        record.setTargetType("SHOP");
        record.setTargetId(shop.getId());
        record.setTargetName(shop.getName());
        record.setAuditorId(adminId);
        record.setAuditorName(adminName);
        record.setResult(pass ? 1 : 0);
        record.setRemark(dto.getReason());
        auditRecordMapper.insert(record);
    }

    public List<ShopVO> toVOList(List<Shop> shops) {
        if (shops.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> shopIds = shops.stream().map(Shop::getId).collect(Collectors.toList());
        Map<Long, Long> productCounts = productMapper.selectList(new LambdaQueryWrapper<Product>()
                        .in(Product::getShopId, shopIds))
                .stream().collect(Collectors.groupingBy(Product::getShopId, Collectors.counting()));
        Map<Long, Long> orderCounts = ordersMapper.selectList(new LambdaQueryWrapper<Orders>()
                        .in(Orders::getShopId, shopIds))
                .stream().collect(Collectors.groupingBy(Orders::getShopId, Collectors.counting()));
        Map<Long, String> ownerNames = userMapper.selectBatchIds(
                        shops.stream().map(Shop::getUserId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(SysUser::getId, SysUser::getRealName));
        List<ShopVO> result = new ArrayList<>(shops.size());
        for (Shop shop : shops) {
            ShopVO vo = new ShopVO();
            org.springframework.beans.BeanUtils.copyProperties(shop, vo);
            vo.setProductCount(productCounts.getOrDefault(shop.getId(), 0L));
            vo.setOrderCount(orderCounts.getOrDefault(shop.getId(), 0L));
            vo.setOwnerName(ownerNames.get(shop.getUserId()));
            result.add(vo);
        }
        return result;
    }

    private void copy(ShopApplyDTO dto, Shop shop) {
        shop.setName(dto.getName());
        shop.setDescription(dto.getDescription());
        shop.setProvince(dto.getProvince());
        shop.setCity(dto.getCity());
        shop.setAddress(dto.getAddress());
        shop.setContactName(dto.getContactName());
        shop.setContactPhone(dto.getContactPhone());
        shop.setLicenseNo(dto.getLicenseNo());
    }
}

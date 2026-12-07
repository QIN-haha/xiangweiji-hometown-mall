package com.xxgc.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxgc.mall.common.BizException;
import com.xxgc.mall.common.OrderStatus;
import com.xxgc.mall.common.PageResult;
import com.xxgc.mall.common.ResultCode;
import com.xxgc.mall.domain.dto.ReviewDTO;
import com.xxgc.mall.domain.entity.OrderItem;
import com.xxgc.mall.domain.entity.Orders;
import com.xxgc.mall.domain.entity.Review;
import com.xxgc.mall.domain.entity.SysUser;
import com.xxgc.mall.domain.mapper.OrderItemMapper;
import com.xxgc.mall.domain.mapper.OrdersMapper;
import com.xxgc.mall.domain.mapper.ReviewMapper;
import com.xxgc.mall.domain.mapper.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * 商品评价。
 *
 * @author 秦建业
 */
@Service
public class ReviewService extends ServiceImpl<ReviewMapper, Review> {

    /** 未填写评分时按满分计算 */
    private static final int DEFAULT_RATING = 5;

    @Resource
    private OrdersMapper ordersMapper;

    @Resource
    private OrderItemMapper orderItemMapper;

    @Resource
    private SysUserMapper userMapper;

    @Transactional(rollbackFor = Exception.class)
    public void create(Long userId, ReviewDTO dto) {
        Orders order = ordersMapper.selectById(dto.getOrderId());
        if (order == null || !order.getUserId().equals(userId)
                || order.getStatus() != OrderStatus.FINISHED) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR);
        }
        OrderItem item = orderItemMapper.selectOne(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, dto.getOrderId())
                .eq(OrderItem::getProductId, dto.getProductId()));
        if (item == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        if (item.getReviewed() != null && item.getReviewed() == 1) {
            throw new BizException(ResultCode.REPEAT_REVIEW);
        }
        SysUser user = userMapper.selectById(userId);
        Review review = new Review();
        review.setOrderId(dto.getOrderId());
        review.setProductId(dto.getProductId());
        review.setUserId(userId);
        review.setUserName(maskName(user == null ? "匿名用户" : user.getRealName()));
        review.setAvatar(user == null ? null : user.getAvatar());
        review.setRating(dto.getRating() == null ? DEFAULT_RATING : dto.getRating());
        review.setContent(dto.getContent());
        review.setImages(dto.getImages());
        save(review);

        item.setReviewed(1);
        orderItemMapper.updateById(item);
    }

    public PageResult<Review> myReviews(Long userId, int pageNum, int pageSize) {
        Page<Review> page = page(new Page<>(pageNum, pageSize), new LambdaQueryWrapper<Review>()
                .eq(Review::getUserId, userId).orderByDesc(Review::getCreateTime));
        return new PageResult<>(page.getTotal(), page.getRecords());
    }

    public void reply(Long reviewId, Long shopId, String content) {
        Review review = getById(reviewId);
        if (review == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        review.setReply(content);
        updateById(review);
    }

    private String maskName(String name) {
        if (name == null || name.length() <= 1) {
            return "匿名用户";
        }
        return name.substring(0, 1) + "**";
    }
}

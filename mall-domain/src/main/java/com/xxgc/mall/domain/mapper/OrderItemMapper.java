package com.xxgc.mall.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xxgc.mall.domain.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单明细表的数据访问接口
 *
 * @author 秦建业
 */
@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}

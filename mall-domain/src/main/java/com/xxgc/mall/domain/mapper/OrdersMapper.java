package com.xxgc.mall.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xxgc.mall.domain.entity.Orders;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单主表的数据访问接口
 *
 * @author 秦建业
 */
@Mapper
public interface OrdersMapper extends BaseMapper<Orders> {
}

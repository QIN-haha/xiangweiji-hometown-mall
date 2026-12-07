package com.xxgc.mall.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xxgc.mall.domain.entity.CartItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 购物车明细表的数据访问接口
 *
 * @author 秦建业
 */
@Mapper
public interface CartItemMapper extends BaseMapper<CartItem> {
}

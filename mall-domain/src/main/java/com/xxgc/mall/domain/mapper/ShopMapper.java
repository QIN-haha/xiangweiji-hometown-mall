package com.xxgc.mall.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xxgc.mall.domain.entity.Shop;
import org.apache.ibatis.annotations.Mapper;

/**
 * 店铺表的数据访问接口
 *
 * @author 秦建业
 */
@Mapper
public interface ShopMapper extends BaseMapper<Shop> {
}

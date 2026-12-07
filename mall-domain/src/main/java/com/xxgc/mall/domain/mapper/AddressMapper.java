package com.xxgc.mall.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xxgc.mall.domain.entity.Address;
import org.apache.ibatis.annotations.Mapper;

/**
 * 收货地址表的数据访问接口
 *
 * @author 秦建业
 */
@Mapper
public interface AddressMapper extends BaseMapper<Address> {
}

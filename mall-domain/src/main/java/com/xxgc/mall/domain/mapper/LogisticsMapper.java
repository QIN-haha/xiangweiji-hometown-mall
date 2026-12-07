package com.xxgc.mall.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xxgc.mall.domain.entity.Logistics;
import org.apache.ibatis.annotations.Mapper;

/**
 * 物流信息表的数据访问接口
 *
 * @author 秦建业
 */
@Mapper
public interface LogisticsMapper extends BaseMapper<Logistics> {
}

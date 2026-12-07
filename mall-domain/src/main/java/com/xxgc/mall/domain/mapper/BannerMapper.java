package com.xxgc.mall.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xxgc.mall.domain.entity.Banner;
import org.apache.ibatis.annotations.Mapper;

/**
 * 首页轮播图表的数据访问接口
 *
 * @author 秦建业
 */
@Mapper
public interface BannerMapper extends BaseMapper<Banner> {
}

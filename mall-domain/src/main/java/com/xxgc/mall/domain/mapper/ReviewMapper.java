package com.xxgc.mall.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xxgc.mall.domain.entity.Review;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品评价表的数据访问接口
 *
 * @author 秦建业
 */
@Mapper
public interface ReviewMapper extends BaseMapper<Review> {
}

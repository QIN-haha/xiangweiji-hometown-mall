package com.xxgc.mall.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xxgc.mall.domain.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    /**
     * 下单扣减库存，stock >= qty 作为条件，避免并发超卖。
     */
    @Update("UPDATE product SET stock = stock - #{qty}, sales = sales + #{qty}, "
            + "update_time = CURRENT_TIMESTAMP WHERE id = #{id} AND status = 1 AND stock >= #{qty}")
    int deductStock(@Param("id") Long id, @Param("qty") int qty);

    @Update("UPDATE product SET stock = stock + #{qty}, sales = CASE WHEN sales >= #{qty} "
            + "THEN sales - #{qty} ELSE 0 END, update_time = CURRENT_TIMESTAMP WHERE id = #{id}")
    int restoreStock(@Param("id") Long id, @Param("qty") int qty);
}

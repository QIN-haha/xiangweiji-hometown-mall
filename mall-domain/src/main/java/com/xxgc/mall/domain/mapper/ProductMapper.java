package com.xxgc.mall.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xxgc.mall.domain.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 商品表的数据访问接口，包含带条件的库存扣减与回补
 *
 * @author 秦建业
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    /**
     * 下单扣减库存，stock >= qty 作为条件，避免并发超卖。
     *
     * @param id  商品主键
     * @param qty 扣减数量
     * @return 受影响行数，0 表示库存不足或商品已下架
     */
    @Update("UPDATE product SET stock = stock - #{qty}, sales = sales + #{qty}, "
            + "update_time = CURRENT_TIMESTAMP WHERE id = #{id} AND status = 1 AND stock >= #{qty}")
    int deductStock(@Param("id") Long id, @Param("qty") int qty);

    /**
     * 取消订单或退款时回补库存与销量。
     *
     * @param id  商品主键
     * @param qty 回补数量
     * @return 受影响行数
     */
    @Update("UPDATE product SET stock = stock + #{qty}, sales = CASE WHEN sales >= #{qty} "
            + "THEN sales - #{qty} ELSE 0 END, update_time = CURRENT_TIMESTAMP WHERE id = #{id}")
    int restoreStock(@Param("id") Long id, @Param("qty") int qty);
}

package com.xxgc.mall.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xxgc.mall.domain.entity.PaymentRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 支付记录表的数据访问接口
 *
 * @author 秦建业
 */
@Mapper
public interface PaymentRecordMapper extends BaseMapper<PaymentRecord> {
}

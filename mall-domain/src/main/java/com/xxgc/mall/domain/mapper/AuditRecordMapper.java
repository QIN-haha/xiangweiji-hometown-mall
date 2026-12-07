package com.xxgc.mall.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xxgc.mall.domain.entity.AuditRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 审核记录表的数据访问接口
 *
 * @author 秦建业
 */
@Mapper
public interface AuditRecordMapper extends BaseMapper<AuditRecord> {
}

package com.xxgc.mall.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xxgc.mall.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品收藏。
 *
 * @author 秦建业
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("favorite")
public class Favorite extends BaseEntity {

    private Long userId;
    private Long productId;
}

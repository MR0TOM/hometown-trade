package com.hometown.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hometown.domain.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * OrderItem 表数据访问接口，继承 MyBatis-Plus BaseMapper 获得单表增删改查能力。
 */
@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}

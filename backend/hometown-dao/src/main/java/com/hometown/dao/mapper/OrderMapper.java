package com.hometown.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hometown.domain.entity.Order;
import org.apache.ibatis.annotations.Mapper;

/**
 * Order 表数据访问接口，继承 MyBatis-Plus BaseMapper 获得单表增删改查能力。
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}

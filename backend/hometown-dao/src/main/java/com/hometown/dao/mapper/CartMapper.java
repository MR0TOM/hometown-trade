package com.hometown.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hometown.domain.entity.Cart;
import org.apache.ibatis.annotations.Mapper;

/**
 * Cart 表数据访问接口，继承 MyBatis-Plus BaseMapper 获得单表增删改查能力。
 */
@Mapper
public interface CartMapper extends BaseMapper<Cart> {
}

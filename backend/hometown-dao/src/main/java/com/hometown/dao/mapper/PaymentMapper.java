package com.hometown.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hometown.domain.entity.Payment;
import org.apache.ibatis.annotations.Mapper;

/**
 * Payment 表数据访问接口，继承 MyBatis-Plus BaseMapper 获得单表增删改查能力。
 */
@Mapper
public interface PaymentMapper extends BaseMapper<Payment> {
}

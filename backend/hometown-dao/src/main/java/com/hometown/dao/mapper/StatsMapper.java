package com.hometown.dao.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

/**
 * 统计查询：使用原生 SQL 完成聚合，避免把统计逻辑散落在 Service 中。
 */
@Mapper
public interface StatsMapper {

    @Select("select count(*) from sys_user where role_code = 'USER'")
    Long countBuyers();

    @Select("select count(*) from shop")
    Long countShops();

    @Select("select count(*) from product where status = 1")
    Long countOnSaleProducts();

    @Select("select count(*) from orders")
    Long countOrders();

    @Select("select count(*) from orders where date(create_time) = curdate()")
    Long countTodayOrders();

    @Select("select count(*) from shop where status = 0")
    Long countPendingShops();

    @Select("select count(*) from product where status = 0")
    Long countPendingProducts();

    @Select("select ifnull(sum(pay_amount), 0) from orders where status in (1, 2, 3)")
    BigDecimal sumPaidAmount();

    @Select("select ifnull(sum(pay_amount), 0) from orders where status in (1, 2, 3) and date(create_time) = curdate()")
    BigDecimal sumTodayAmount();

    @Select("select count(*) from product where shop_id = #{shopId} and status = 1")
    Long countShopOnSale(@Param("shopId") Long shopId);

    @Select("select count(*) from orders where shop_id = #{shopId}")
    Long countShopOrders(@Param("shopId") Long shopId);

    @Select("select count(*) from orders where shop_id = #{shopId} and status = 1")
    Long countShopPendingShip(@Param("shopId") Long shopId);

    @Select("select ifnull(sum(pay_amount), 0) from orders where shop_id = #{shopId} and status in (1, 2, 3)")
    BigDecimal sumShopAmount(@Param("shopId") Long shopId);

    @Select("select count(*) from review r join product p on r.product_id = p.id where p.shop_id = #{shopId} and r.reply is null")
    Long countShopUnrepliedReviews(@Param("shopId") Long shopId);

    @Select("select count(*) from orders where shop_id = #{shopId} and date(create_time) = curdate()")
    Long countShopTodayOrders(@Param("shopId") Long shopId);

    @Select("select ifnull(sum(pay_amount), 0) from orders where shop_id = #{shopId} and status in (1, 2, 3) and date(create_time) = curdate()")
    BigDecimal sumShopTodayAmount(@Param("shopId") Long shopId);
}

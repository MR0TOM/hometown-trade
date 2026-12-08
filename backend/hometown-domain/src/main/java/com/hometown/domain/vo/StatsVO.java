package com.hometown.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "平台/店铺统计数据")
public class StatsVO {

    private Long userCount;

    private Long shopCount;

    private Long productCount;

    private Long orderCount;

    private Long todayOrderCount;

    private Long pendingShopCount;

    private Long pendingProductCount;

    private BigDecimal totalAmount;

    private BigDecimal todayAmount;

    private Long pendingShipCount;

    private Long pendingReviewCount;
}
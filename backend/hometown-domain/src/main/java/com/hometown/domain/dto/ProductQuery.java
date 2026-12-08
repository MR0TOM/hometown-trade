package com.hometown.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "商品列表查询条件")
public class ProductQuery {

    private Integer pageNum = 1;

    private Integer pageSize = 12;

    private String keyword;

    private Long categoryId;

    private Long shopId;

    private BigDecimal minPrice;

    private BigDecimal maxPrice;

    @Schema(description = "排序：default / sales / priceAsc / priceDesc / newest")
    private String sort = "default";

    @Schema(description = "商品状态，后台使用：0 待审核 1 上架 2 下架 3 驳回")
    private Integer status;
}
package com.hometown.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "购物车行展示对象")
public class CartItemVO {

    private Long id;

    private Long productId;

    private String productName;

    private String mainImage;

    private BigDecimal price;

    private Integer stock;

    private Integer quantity;

    private Integer checked;

    private Long shopId;

    private String shopName;

    private String unit;

    private String origin;

    @Schema(description = "商品当前状态，1 表示可购买")
    private Integer productStatus;
}
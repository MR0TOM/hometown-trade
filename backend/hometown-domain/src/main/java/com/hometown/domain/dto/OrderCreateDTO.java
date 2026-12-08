package com.hometown.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "创建订单参数：购物车结算或立即购买二选一")
public class OrderCreateDTO {

    @NotNull(message = "请选择收货地址")
    private Long addressId;

    @Schema(description = "购物车行 id 列表（购物车结算时传）")
    private List<Long> cartIds;

    @Schema(description = "立即购买的商品 id")
    private Long productId;

    @Schema(description = "立即购买的数量")
    private Integer quantity;

    private String remark;
}
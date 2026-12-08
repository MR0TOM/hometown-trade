package com.hometown.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "加入购物车参数")
public class CartAddDTO {

    @NotNull(message = "商品 id 不能为空")
    private Long productId;

    @Min(value = 1, message = "数量至少为 1")
    @Max(value = 99, message = "单次最多购买 99 件")
    private Integer quantity = 1;
}
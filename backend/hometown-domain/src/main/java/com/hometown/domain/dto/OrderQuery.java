package com.hometown.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "订单列表查询条件")
public class OrderQuery {

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    @Schema(description = "订单状态，不传表示全部")
    private Integer status;

    @Schema(description = "订单号模糊查询")
    private String orderNo;
}
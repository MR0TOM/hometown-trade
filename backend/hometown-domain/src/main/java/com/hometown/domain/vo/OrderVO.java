package com.hometown.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "订单展示对象")
public class OrderVO {

    private Long id;

    private String orderNo;

    private Long shopId;

    private String shopName;

    private Integer status;

    private String statusText;

    private BigDecimal totalAmount;

    private BigDecimal payAmount;

    private BigDecimal freight;

    private String receiverName;

    private String receiverPhone;

    private String receiverAddress;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime payTime;

    private LocalDateTime shipTime;

    private LocalDateTime finishTime;

    private List<Item> items;

    @Data
    @Schema(description = "订单内商品明细")
    public static class Item {

        private Long id;

        private Long productId;

        private String productName;

        private String productImage;

        private BigDecimal price;

        private Integer quantity;

        private BigDecimal subtotal;

        private Boolean reviewed;
    }
}
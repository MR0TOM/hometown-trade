package com.hometown.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "商品展示对象")
public class ProductVO {

    private Long id;

    private Long shopId;

    private String shopName;

    private Long categoryId;

    private String categoryName;

    private String name;

    private String subtitle;

    private String mainImage;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private Integer stock;

    private Integer sales;

    private String unit;

    private String origin;

    private String description;

    private Integer status;

    private String auditRemark;

    private Boolean favorite = false;

    private List<String> images;

    private LocalDateTime createTime;
}
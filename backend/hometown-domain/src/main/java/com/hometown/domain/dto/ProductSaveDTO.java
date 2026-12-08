package com.hometown.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "商家新增/修改商品参数")
public class ProductSaveDTO {

    private Long id;

    @NotNull(message = "请选择商品分类")
    private Long categoryId;

    @NotBlank(message = "商品名称不能为空")
    @Size(max = 60, message = "商品名称最长 60 个字符")
    private String name;

    @Size(max = 80, message = "副标题最长 80 个字符")
    private String subtitle;

    private String mainImage;

    @NotNull(message = "售价不能为空")
    @DecimalMin(value = "0.01", message = "售价必须大于 0")
    private BigDecimal price;

    private BigDecimal originalPrice;

    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能为负数")
    private Integer stock;

    @NotBlank(message = "规格单位不能为空")
    private String unit;

    @NotBlank(message = "产地不能为空")
    private String origin;

    private String description;

    @Schema(description = "详情图 url 列表")
    private List<String> images;
}
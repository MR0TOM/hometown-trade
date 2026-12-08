package com.hometown.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "审核参数：商品审核、店铺审核共用")
public class AuditDTO {

    @NotNull(message = "审核结果不能为空")
    @Min(value = 0, message = "状态值不正确")
    @Max(value = 3, message = "状态值不正确")
    @Schema(description = "1 通过 / 2 下架或禁用 / 3 驳回（仅商品）")
    private Integer status;

    private String remark;
}
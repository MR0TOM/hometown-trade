package com.hometown.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "店铺资料参数")
public class ShopSaveDTO {

    @NotBlank(message = "店铺名称不能为空")
    private String name;

    private String logo;

    @NotBlank(message = "请选择店铺所在省份")
    private String province;

    @NotBlank(message = "请选择店铺所在城市")
    private String city;

    private String address;

    private String intro;
}
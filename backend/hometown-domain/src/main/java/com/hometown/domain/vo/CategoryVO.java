package com.hometown.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "分类树节点")
public class CategoryVO {

    private Long id;

    private Long parentId;

    private String name;

    private String icon;

    private Integer sort;

    private List<CategoryVO> children = new ArrayList<>();
}
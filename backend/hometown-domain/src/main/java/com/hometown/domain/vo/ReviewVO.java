package com.hometown.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "评价展示对象")
public class ReviewVO {

    private Long id;

    private Long orderId;

    private Long productId;

    private String productName;

    private String nickname;

    private String avatar;

    private Integer rating;

    private String content;

    private String images;

    private String reply;

    private LocalDateTime createTime;
}
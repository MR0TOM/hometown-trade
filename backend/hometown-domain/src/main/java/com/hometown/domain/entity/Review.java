package com.hometown.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商品评价，一条订单明细只能评价一次。
 */
@Data
@TableName("review")
public class Review implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private Long productId;

    private Long userId;

    /** 1-5 星 */
    private Integer rating;

    private String content;

    /** 多张图片以英文逗号分隔 */
    private String images;

    /** 商家回复 */
    private String reply;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
package com.hometown.web.controller;

import com.hometown.common.api.PageResult;
import com.hometown.common.api.R;
import com.hometown.common.security.RoleConst;
import com.hometown.common.security.UserContext;
import com.hometown.domain.dto.ReviewCreateDTO;
import com.hometown.domain.vo.ReviewVO;
import com.hometown.service.review.ReviewService;
import com.hometown.web.security.RequireRole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "评价")
@RestController
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "发表评价")
    @PostMapping("/api/reviews")
    public R<Void> create(@Valid @RequestBody ReviewCreateDTO dto) {
        reviewService.create(UserContext.userId(), dto);
        return R.ok("评价成功", null);
    }

    @Operation(summary = "商品评价列表")
    @GetMapping("/api/products/{productId}/reviews")
    public R<PageResult<ReviewVO>> pageByProduct(@PathVariable Long productId,
                                                 @RequestParam(defaultValue = "1") int pageNum,
                                                 @RequestParam(defaultValue = "5") int pageSize) {
        return R.ok(reviewService.pageByProduct(productId, pageNum, pageSize));
    }

    @Operation(summary = "商家收到的评价")
    @GetMapping("/api/seller/reviews")
    @RequireRole(RoleConst.SELLER)
    public R<PageResult<ReviewVO>> pageBySeller(@RequestParam(defaultValue = "1") int pageNum,
                                                @RequestParam(defaultValue = "10") int pageSize) {
        return R.ok(reviewService.pageBySeller(UserContext.shopId(), pageNum, pageSize));
    }

    @Operation(summary = "商家回复评价")
    @PutMapping("/api/seller/reviews/{id}/reply")
    @RequireRole(RoleConst.SELLER)
    public R<Void> reply(@PathVariable Long id, @RequestBody Map<String, String> body) {
        reviewService.reply(UserContext.shopId(), id, body.getOrDefault("reply", ""));
        return R.ok("回复成功", null);
    }
}

package com.hometown.web.controller;

import com.hometown.common.api.PageResult;
import com.hometown.common.api.R;
import com.hometown.common.security.UserContext;
import com.hometown.domain.dto.ProductQuery;
import com.hometown.domain.vo.ProductVO;
import com.hometown.service.product.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "商品浏览")
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "商品分页检索（关键词/分类/价格区间/排序）")
    @GetMapping
    public R<PageResult<ProductVO>> page(ProductQuery query) {
        Long userId = UserContext.get() == null ? null : UserContext.get().getUserId();
        return R.ok(productService.page(query, userId, false));
    }

    @Operation(summary = "商品详情")
    @GetMapping("/{id}")
    public R<ProductVO> detail(@PathVariable Long id) {
        Long userId = UserContext.get() == null ? null : UserContext.get().getUserId();
        return R.ok(productService.detail(id, userId));
    }

    @Operation(summary = "热销商品")
    @GetMapping("/hot")
    public R<List<ProductVO>> hot(@RequestParam(defaultValue = "8") int limit) {
        return R.ok(productService.hot(limit));
    }
}

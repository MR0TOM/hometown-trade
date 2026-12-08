package com.hometown.web.controller;

import com.hometown.common.api.PageResult;
import com.hometown.common.api.R;
import com.hometown.common.security.UserContext;
import com.hometown.domain.dto.ProductQuery;
import com.hometown.domain.entity.Shop;
import com.hometown.domain.vo.ProductVO;
import com.hometown.service.product.ProductService;
import com.hometown.service.shop.ShopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "店铺")
@RestController
@RequestMapping("/api/shops")
@RequiredArgsConstructor
public class ShopController {

    private final ShopService shopService;
    private final ProductService productService;

    @Operation(summary = "店铺列表")
    @GetMapping
    public R<PageResult<Shop>> page(@RequestParam(defaultValue = "1") int pageNum,
                                    @RequestParam(defaultValue = "8") int pageSize,
                                    @RequestParam(required = false) String keyword) {
        return R.ok(shopService.pageOpen(keyword, pageNum, pageSize));
    }

    @Operation(summary = "店铺详情")
    @GetMapping("/{id}")
    public R<Shop> detail(@PathVariable Long id) {
        return R.ok(shopService.detail(id));
    }

    @Operation(summary = "店铺在售商品")
    @GetMapping("/{id}/products")
    public R<PageResult<ProductVO>> products(@PathVariable Long id,
                                             @RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "12") int pageSize) {
        ProductQuery query = new ProductQuery();
        query.setPageNum(pageNum);
        query.setPageSize(pageSize);
        query.setShopId(id);
        Long userId = UserContext.get() == null ? null : UserContext.get().getUserId();
        return R.ok(productService.page(query, userId, false));
    }
}

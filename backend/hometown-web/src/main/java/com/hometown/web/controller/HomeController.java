package com.hometown.web.controller;

import com.hometown.common.api.R;
import com.hometown.domain.entity.Shop;
import com.hometown.domain.vo.CategoryVO;
import com.hometown.domain.vo.ProductVO;
import com.hometown.service.category.CategoryService;
import com.hometown.service.product.ProductService;
import com.hometown.service.shop.ShopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "首页聚合")
@RestController
@RequestMapping("/api/home")
@RequiredArgsConstructor
public class HomeController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final ShopService shopService;

    @Operation(summary = "首页数据：分类、热销商品、推荐店铺")
    @GetMapping
    public R<Map<String, Object>> home() {
        Map<String, Object> data = new LinkedHashMap<>();
        List<CategoryVO> categories = categoryService.tree();
        List<ProductVO> hot = productService.hot(8);
        List<Shop> shops = shopService.pageOpen(null, 1, 4).getList();
        data.put("categories", categories);
        data.put("hotProducts", hot);
        data.put("shops", shops);
        return R.ok(data);
    }
}

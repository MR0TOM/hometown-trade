package com.hometown.web.controller;

import com.hometown.common.api.PageResult;
import com.hometown.common.api.R;
import com.hometown.common.api.ResultCode;
import com.hometown.common.exception.BizException;
import com.hometown.common.security.RoleConst;
import com.hometown.common.security.UserContext;
import com.hometown.domain.dto.OrderQuery;
import com.hometown.domain.dto.ProductQuery;
import com.hometown.domain.dto.ProductSaveDTO;
import com.hometown.domain.dto.ShopSaveDTO;
import com.hometown.domain.entity.Shop;
import com.hometown.domain.vo.OrderVO;
import com.hometown.domain.vo.ProductVO;
import com.hometown.domain.vo.StatsVO;
import com.hometown.service.order.OrderService;
import com.hometown.service.product.ProductService;
import com.hometown.service.shop.ShopService;
import com.hometown.service.stats.StatsService;
import com.hometown.web.security.RequireRole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "商家中心")
@RestController
@RequestMapping("/api/seller")
@RequireRole(RoleConst.SELLER)
@RequiredArgsConstructor
public class SellerController {

    private final ShopService shopService;
    private final ProductService productService;
    private final OrderService orderService;
    private final StatsService statsService;

    @Operation(summary = "我的店铺")
    @GetMapping("/shop")
    public R<Shop> myShop() {
        return R.ok(shopService.myShop(UserContext.userId()));
    }

    @Operation(summary = "修改店铺资料")
    @PutMapping("/shop")
    public R<Void> updateShop(@Valid @RequestBody ShopSaveDTO dto) {
        shopService.saveMyShop(UserContext.userId(), dto);
        return R.ok("店铺资料已保存", null);
    }

    @Operation(summary = "店铺经营数据")
    @GetMapping("/stats")
    public R<StatsVO> stats() {
        return R.ok(statsService.seller(UserContext.shopId()));
    }

    @Operation(summary = "商品管理列表")
    @GetMapping("/products")
    public R<PageResult<ProductVO>> products(ProductQuery query) {
        return R.ok(productService.pageSeller(UserContext.shopId(), query));
    }

    @Operation(summary = "新增/编辑商品（提交后进入审核）")
    @PostMapping("/products")
    public R<Long> saveProduct(@Valid @RequestBody ProductSaveDTO dto) {
        requireShop();
        return R.ok("已提交，等待平台审核", productService.save(UserContext.shopId(), dto));
    }

    @Operation(summary = "上架/下架商品")
    @PutMapping("/products/{id}/status")
    public R<Void> updateProductStatus(@PathVariable Long id, @RequestParam Integer status) {
        requireShop();
        productService.updateStatus(UserContext.shopId(), id, status);
        return R.ok("操作成功", null);
    }

    @Operation(summary = "删除商品")
    @DeleteMapping("/products/{id}")
    public R<Void> deleteProduct(@PathVariable Long id) {
        requireShop();
        productService.delete(UserContext.shopId(), id);
        return R.ok("商品已删除", null);
    }

    @Operation(summary = "店铺订单")
    @GetMapping("/orders")
    public R<PageResult<OrderVO>> orders(OrderQuery query) {
        return R.ok(orderService.pageSeller(UserContext.shopId(), query));
    }

    @Operation(summary = "订单详情（商家视角）")
    @GetMapping("/orders/{id}")
    public R<OrderVO> orderDetail(@PathVariable Long id) {
        OrderVO vo = orderService.detail(id, null, true);
        if (!UserContext.shopId().equals(vo.getShopId())) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        return R.ok(vo);
    }

    @Operation(summary = "发货")
    @PostMapping("/orders/{id}/ship")
    public R<Void> ship(@PathVariable Long id) {
        orderService.ship(UserContext.shopId(), id);
        return R.ok("已发货", null);
    }

    private void requireShop() {
        if (UserContext.shopId() == null) {
            throw new BizException(ResultCode.SHOP_NOT_FOUND);
        }
    }
}

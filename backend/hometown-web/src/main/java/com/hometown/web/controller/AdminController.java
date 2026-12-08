package com.hometown.web.controller;

import com.hometown.common.api.PageResult;
import com.hometown.common.api.R;
import com.hometown.common.security.RoleConst;
import com.hometown.domain.dto.AuditDTO;
import com.hometown.domain.dto.OrderQuery;
import com.hometown.domain.dto.ProductQuery;
import com.hometown.domain.entity.Shop;
import com.hometown.domain.vo.OrderVO;
import com.hometown.domain.vo.ProductVO;
import com.hometown.domain.vo.StatsVO;
import com.hometown.domain.vo.UserVO;
import com.hometown.service.order.OrderService;
import com.hometown.service.product.ProductService;
import com.hometown.service.shop.ShopService;
import com.hometown.service.stats.StatsService;
import com.hometown.service.user.UserService;
import com.hometown.web.security.RequireRole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "平台后台")
@RestController
@RequestMapping("/api/admin")
@RequireRole(RoleConst.ADMIN)
@RequiredArgsConstructor
public class AdminController {

    private final StatsService statsService;
    private final UserService userService;
    private final ShopService shopService;
    private final ProductService productService;
    private final OrderService orderService;

    @Operation(summary = "平台数据看板")
    @GetMapping("/stats")
    public R<StatsVO> stats() {
        return R.ok(statsService.platform());
    }

    @Operation(summary = "用户列表")
    @GetMapping("/users")
    public R<PageResult<UserVO>> users(@RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "10") int pageSize,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) String roleCode) {
        return R.ok(userService.page(pageNum, pageSize, keyword, roleCode));
    }

    @Operation(summary = "启用/禁用用户")
    @PutMapping("/users/{id}/status")
    public R<Void> userStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateStatus(id, status);
        return R.ok("操作成功", null);
    }

    @Operation(summary = "店铺列表（含待审核）")
    @GetMapping("/shops")
    public R<PageResult<Shop>> shops(@RequestParam(defaultValue = "1") int pageNum,
                                     @RequestParam(defaultValue = "10") int pageSize,
                                     @RequestParam(required = false) Integer status,
                                     @RequestParam(required = false) String keyword) {
        return R.ok(shopService.pageAdmin(keyword, status, pageNum, pageSize));
    }

    @Operation(summary = "店铺审核")
    @PutMapping("/shops/{id}/audit")
    public R<Void> auditShop(@PathVariable Long id, @Valid @RequestBody AuditDTO dto) {
        shopService.audit(id, dto);
        return R.ok("审核完成", null);
    }

    @Operation(summary = "商品列表（含待审核）")
    @GetMapping("/products")
    public R<PageResult<ProductVO>> products(ProductQuery query) {
        return R.ok(productService.page(query, null, true));
    }

    @Operation(summary = "商品审核")
    @PutMapping("/products/{id}/audit")
    public R<Void> auditProduct(@PathVariable Long id, @Valid @RequestBody AuditDTO dto) {
        productService.audit(id, dto);
        return R.ok("审核完成", null);
    }

    @Operation(summary = "平台订单")
    @GetMapping("/orders")
    public R<PageResult<OrderVO>> orders(OrderQuery query) {
        return R.ok(orderService.pageAdmin(query));
    }

    @Operation(summary = "同意退款")
    @PutMapping("/orders/{id}/refund")
    public R<Void> refund(@PathVariable Long id) {
        orderService.approveRefund(id);
        return R.ok("退款已完成", null);
    }
}

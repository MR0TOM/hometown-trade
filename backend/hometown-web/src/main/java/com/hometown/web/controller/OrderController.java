package com.hometown.web.controller;

import com.hometown.common.api.PageResult;
import com.hometown.common.api.R;
import com.hometown.common.security.UserContext;
import com.hometown.domain.dto.OrderCreateDTO;
import com.hometown.domain.dto.OrderQuery;
import com.hometown.domain.vo.OrderVO;
import com.hometown.service.order.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "订单")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "创建订单（购物车结算或立即购买，跨店铺自动拆单）")
    @PostMapping
    public R<List<Long>> create(@Valid @RequestBody OrderCreateDTO dto) {
        return R.ok("下单成功", orderService.create(UserContext.userId(), dto));
    }

    @Operation(summary = "我的订单")
    @GetMapping
    public R<PageResult<OrderVO>> page(OrderQuery query) {
        return R.ok(orderService.pageBuyer(UserContext.userId(), query));
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{id}")
    public R<OrderVO> detail(@PathVariable Long id) {
        return R.ok(orderService.detail(id, UserContext.userId(), false));
    }

    @Operation(summary = "模拟支付")
    @PostMapping("/{id}/pay")
    public R<Void> pay(@PathVariable Long id) {
        orderService.pay(UserContext.userId(), id);
        return R.ok("支付成功", null);
    }

    @Operation(summary = "取消订单")
    @PostMapping("/{id}/cancel")
    public R<Void> cancel(@PathVariable Long id) {
        orderService.cancel(UserContext.userId(), id);
        return R.ok("订单已取消", null);
    }

    @Operation(summary = "确认收货")
    @PostMapping("/{id}/confirm")
    public R<Void> confirm(@PathVariable Long id) {
        orderService.confirm(UserContext.userId(), id);
        return R.ok("已确认收货", null);
    }

    @Operation(summary = "申请退款")
    @PostMapping("/{id}/refund")
    public R<Void> refund(@PathVariable Long id) {
        orderService.refund(UserContext.userId(), id);
        return R.ok("退款申请已提交", null);
    }
}

package com.hometown.web.controller;

import com.hometown.common.api.R;
import com.hometown.common.security.UserContext;
import com.hometown.domain.dto.CartAddDTO;
import com.hometown.domain.vo.CartItemVO;
import com.hometown.service.cart.CartService;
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

import java.util.List;

@Tag(name = "购物车")
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @Operation(summary = "购物车列表")
    @GetMapping
    public R<List<CartItemVO>> list() {
        return R.ok(cartService.list(UserContext.userId()));
    }

    @Operation(summary = "加入购物车")
    @PostMapping
    public R<Void> add(@Valid @RequestBody CartAddDTO dto) {
        cartService.add(UserContext.userId(), dto);
        return R.ok("已加入购物车", null);
    }

    @Operation(summary = "修改数量或勾选状态")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id,
                          @RequestParam(required = false) Integer quantity,
                          @RequestParam(required = false) Integer checked) {
        cartService.update(UserContext.userId(), id, quantity, checked);
        return R.ok();
    }

    @Operation(summary = "删除购物车行")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        cartService.remove(UserContext.userId(), id);
        return R.ok("已删除", null);
    }

    @Operation(summary = "清空购物车")
    @DeleteMapping
    public R<Void> clear() {
        cartService.clear(UserContext.userId());
        return R.ok("购物车已清空", null);
    }
}

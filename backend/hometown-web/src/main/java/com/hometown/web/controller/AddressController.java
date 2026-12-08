package com.hometown.web.controller;

import com.hometown.common.api.R;
import com.hometown.common.security.UserContext;
import com.hometown.domain.dto.AddressDTO;
import com.hometown.domain.entity.Address;
import com.hometown.service.address.AddressService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "收货地址")
@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @Operation(summary = "地址列表")
    @GetMapping
    public R<List<Address>> list() {
        return R.ok(addressService.list(UserContext.userId()));
    }

    @Operation(summary = "新增地址")
    @PostMapping
    public R<Void> add(@Valid @RequestBody AddressDTO dto) {
        dto.setId(null);
        addressService.save(UserContext.userId(), dto);
        return R.ok("地址已保存", null);
    }

    @Operation(summary = "修改地址")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody AddressDTO dto) {
        dto.setId(id);
        addressService.save(UserContext.userId(), dto);
        return R.ok("地址已更新", null);
    }

    @Operation(summary = "删除地址")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        addressService.delete(UserContext.userId(), id);
        return R.ok("地址已删除", null);
    }

    @Operation(summary = "设为默认地址")
    @PutMapping("/{id}/default")
    public R<Void> setDefault(@PathVariable Long id) {
        addressService.setDefault(UserContext.userId(), id);
        return R.ok("已设为默认地址", null);
    }
}

package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.entity.UserAddress;
import com.ecommerce.service.AddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "收货地址")
@RestController
@RequestMapping("/address")
@RequiredArgsConstructor
public class AddressController {
    private final AddressService addressService;

    @Operation(summary = "地址列表")
    @GetMapping("/list")
    public Result<List<UserAddress>> getAddressList() {
        try {
            Long userId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
            return Result.success(addressService.getAddressList(userId));
        } catch (Exception e) {
            return Result.success(List.of());
        }
    }

    @Operation(summary = "地址详情")
    @GetMapping("/{id}")
    public Result<UserAddress> getAddress(@PathVariable Long id) {
        return Result.success(addressService.getById(id));
    }

    @Operation(summary = "新增地址")
    @PostMapping("/create")
    public Result<Void> createAddress(@RequestBody UserAddress address) {
        try {
            Long userId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
            address.setUserId(userId);
            addressService.save(address);
            return Result.success();
        } catch (Exception e) {
            return Result.error(401, "请先登录");
        }
    }

    @Operation(summary = "更新地址")
    @PutMapping("/{id}")
    public Result<Void> updateAddress(@PathVariable Long id, @RequestBody UserAddress address) {
        address.setId(id);
        addressService.updateById(address);
        return Result.success();
    }

    @Operation(summary = "删除地址")
    @DeleteMapping("/{id}")
    public Result<Void> deleteAddress(@PathVariable Long id) {
        addressService.removeById(id);
        return Result.success();
    }
}

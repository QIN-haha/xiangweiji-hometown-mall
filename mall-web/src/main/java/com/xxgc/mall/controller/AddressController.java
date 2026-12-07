package com.xxgc.mall.controller;

import com.xxgc.mall.common.R;
import com.xxgc.mall.common.UserContext;
import com.xxgc.mall.domain.dto.AddressDTO;
import com.xxgc.mall.domain.entity.Address;
import com.xxgc.mall.service.AddressService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 收货地址接口。
 */
@Tag(name = "收货地址")
@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Resource
    private AddressService addressService;

    @GetMapping
    public R<List<Address>> list() {
        return R.ok(addressService.list(UserContext.getUserId()));
    }

    @PostMapping
    public R<Address> save(@Valid @RequestBody AddressDTO dto) {
        return R.ok("地址已保存", addressService.saveAddress(UserContext.getUserId(), dto));
    }

    @PutMapping("/{id}")
    public R<Address> update(@PathVariable Long id, @Valid @RequestBody AddressDTO dto) {
        dto.setId(id);
        return R.ok("地址已更新", addressService.updateAddress(UserContext.getUserId(), dto));
    }

    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        addressService.removeAddress(UserContext.getUserId(), id);
        return R.ok("地址已删除", null);
    }
}

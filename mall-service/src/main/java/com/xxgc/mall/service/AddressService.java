package com.xxgc.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxgc.mall.common.BizException;
import com.xxgc.mall.common.ResultCode;
import com.xxgc.mall.domain.dto.AddressDTO;
import com.xxgc.mall.domain.entity.Address;
import com.xxgc.mall.domain.mapper.AddressMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 收货地址。
 *
 * @author 秦建业
 */
@Service
public class AddressService extends ServiceImpl<AddressMapper, Address> {

    public List<Address> list(Long userId) {
        return list(new LambdaQueryWrapper<Address>().eq(Address::getUserId, userId)
                .orderByDesc(Address::getIsDefault).orderByDesc(Address::getUpdateTime));
    }

    public Address saveAddress(Long userId, AddressDTO dto) {
        Address address = new Address();
        address.setUserId(userId);
        address.setReceiverName(dto.getReceiverName());
        address.setPhone(dto.getPhone());
        address.setProvince(dto.getProvince());
        address.setCity(dto.getCity());
        address.setDistrict(dto.getDistrict());
        address.setDetail(dto.getDetail());
        address.setIsDefault(dto.getIsDefault() == null ? 0 : dto.getIsDefault());
        if (address.getIsDefault() == 1) {
            clearDefault(userId);
        }
        save(address);
        return address;
    }

    public Address updateAddress(Long userId, AddressDTO dto) {
        Address address = getById(dto.getId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        address.setReceiverName(dto.getReceiverName());
        address.setPhone(dto.getPhone());
        address.setProvince(dto.getProvince());
        address.setCity(dto.getCity());
        address.setDistrict(dto.getDistrict());
        address.setDetail(dto.getDetail());
        address.setIsDefault(dto.getIsDefault() == null ? 0 : dto.getIsDefault());
        if (address.getIsDefault() == 1) {
            clearDefault(userId);
        }
        updateById(address);
        return address;
    }

    public void removeAddress(Long userId, Long id) {
        Address address = getById(id);
        if (address != null && address.getUserId().equals(userId)) {
            removeById(id);
        }
    }

    private void clearDefault(Long userId) {
        update(new LambdaUpdateWrapper<Address>().eq(Address::getUserId, userId).set(Address::getIsDefault, 0));
    }
}

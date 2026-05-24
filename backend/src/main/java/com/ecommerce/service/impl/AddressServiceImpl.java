package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.entity.UserAddress;
import com.ecommerce.repository.UserAddressMapper;
import com.ecommerce.service.AddressService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AddressServiceImpl extends ServiceImpl<UserAddressMapper, UserAddress> implements AddressService {
    @Override
    public List<UserAddress> getAddressList(Long userId) {
        return list(new LambdaQueryWrapper<UserAddress>().eq(UserAddress::getUserId, userId).orderByDesc(UserAddress::getIsDefault));
    }
    @Override
    public UserAddress getDefaultAddress(Long userId) {
        return getOne(new LambdaQueryWrapper<UserAddress>().eq(UserAddress::getUserId, userId).eq(UserAddress::getIsDefault, true).last("LIMIT 1"));
    }
}

package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.entity.UserAddress;
import java.util.List;

public interface AddressService extends IService<UserAddress> {
    List<UserAddress> getAddressList(Long userId);
    UserAddress getDefaultAddress(Long userId);
}

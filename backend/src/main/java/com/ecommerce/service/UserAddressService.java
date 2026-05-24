package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.entity.UserAddress;

import java.util.List;

/**
 * 用户地址服务接口
 */
public interface UserAddressService extends IService<UserAddress> {

    /**
     * 获取用户地址列表
     */
    List<UserAddress> getUserAddresses(Long userId);

    /**
     * 设置默认地址
     */
    void setDefault(Long addressId, Long userId);
}

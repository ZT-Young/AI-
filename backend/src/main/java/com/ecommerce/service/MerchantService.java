package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.entity.Merchant;

/**
 * 商家服务接口
 */
public interface MerchantService extends IService<Merchant> {

    /**
     * 商家入驻申请
     */
    void apply(Merchant merchant);

    /**
     * 审核商家
     */
    void audit(Long merchantId, Integer status, String remark);
}

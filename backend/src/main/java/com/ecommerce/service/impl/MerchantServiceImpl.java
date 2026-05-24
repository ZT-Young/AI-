package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.entity.Merchant;
import com.ecommerce.repository.MerchantMapper;
import com.ecommerce.service.MerchantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商家服务实现
 */
@Service
@RequiredArgsConstructor
public class MerchantServiceImpl extends ServiceImpl<MerchantMapper, Merchant> implements MerchantService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void apply(Merchant merchant) {
        merchant.setStatus(0); // 待审核
        save(merchant);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long merchantId, Integer status, String remark) {
        Merchant merchant = getById(merchantId);
        merchant.setStatus(status);
        merchant.setAuditRemark(remark);
        updateById(merchant);
    }
}

package org.example.bs_lingxin.member.merchant.service;

import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.member.merchant.dto.MerchantLoginDTO;
import org.example.bs_lingxin.member.merchant.dto.MerchantPageQueryDTO;
import org.example.bs_lingxin.member.merchant.dto.MerchantProfileDTO;
import org.example.bs_lingxin.member.merchant.dto.MerchantSaveDTO;
import org.example.bs_lingxin.member.merchant.entity.Merchant;

import java.util.List;

public interface MerchantService {

    Merchant login(MerchantLoginDTO merchantLoginDTO);

    PageResult<Merchant> selectPage(MerchantPageQueryDTO merchantPageQueryDTO);

    Merchant selectId(Long id);

    Merchant selectName(MerchantPageQueryDTO merchantPageQueryDTO);

    void add(MerchantSaveDTO merchantSaveDTO);

    void updateProfile(Long merchantId, MerchantProfileDTO merchantProfileDTO);

    void updateAdmin(Long merchantId, MerchantSaveDTO merchantSaveDTO);

    void delect(Long id);
}

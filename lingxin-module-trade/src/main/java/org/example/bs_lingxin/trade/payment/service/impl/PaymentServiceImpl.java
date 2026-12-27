package org.example.bs_lingxin.trade.payment.service.impl;

import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.common.enums.ResultCode;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.bs_lingxin.common.exception.BusinessException;
import org.example.bs_lingxin.trade.payment.dto.PaymentCreateDTO;
import org.example.bs_lingxin.trade.payment.dto.PaymentPageQueryDTO;
import org.example.bs_lingxin.trade.payment.entity.Payment;
import org.example.bs_lingxin.trade.payment.mapper.PaymentMappeer;
import org.example.bs_lingxin.trade.payment.service.PaymentService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;


/** 支付单业务实现：创建、分页、详情与更新 */
@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentMappeer paymentMappeer;

    public PaymentServiceImpl(PaymentMappeer paymentMappeer) {
        this.paymentMappeer = paymentMappeer;
    }

    /**
     * 生成支付单
     * */
    @Override
    public void addPayment(PaymentCreateDTO paymentCreateDTO) {
        Payment payment = new Payment();
        BeanUtils.copyProperties(paymentCreateDTO, payment);
        int insert = paymentMappeer.insert(payment);
        if (insert <= 0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     * 支付流水分页，空结果返回空页
     * */
    @Override
    public PageResult<Payment> selectPagePayment(PaymentPageQueryDTO paymentPageQueryDTO) {
        Long current = paymentPageQueryDTO.getCurrent();
        Long size = paymentPageQueryDTO.getSize();
        if (current == null || current < 1) {
            throw new BusinessException(ResultCode.PAGE_INVALID);
        }
        if (size == null || size < 1) {
            throw new BusinessException(ResultCode.PAGE_SIZE_INVALID);
        }
        if (current > 50) {
            throw new BusinessException(ResultCode.PAGE_TOO_LARGE);
        }
        Long userId = StpUtil.getLoginIdAsLong();
        LambdaQueryWrapper<Payment> wrapper = Wrappers.lambdaQuery(Payment.class)
                .eq(Payment::getUserId,userId)
                .eq(StringUtils.hasText(paymentPageQueryDTO.getOrderNo()), Payment::getOrderNo, paymentPageQueryDTO.getOrderNo())
                .eq(StringUtils.hasText(paymentPageQueryDTO.getPaymentNo()), Payment::getPaymentNo, paymentPageQueryDTO.getPaymentNo())
                .eq(paymentPageQueryDTO.getPayStatus() != null, Payment::getPayStatus, paymentPageQueryDTO.getPayStatus())
                .eq(StringUtils.hasText(paymentPageQueryDTO.getPayMethod()), Payment::getPayMethod, paymentPageQueryDTO.getPayMethod());
        IPage<Payment> page = new Page<>(current, size);
        IPage<Payment> paymentIPage = paymentMappeer.selectPage(page, wrapper);
        return PageResult.of(paymentIPage.getRecords(), paymentIPage.getTotal(), current, size);
    }

    /**
     * 查询支付单详情，查不到返回空列表
     * */
    @Override
    public List<Payment> selectPaymentId(String tradeNo) {
        Long userId = StpUtil.getLoginIdAsLong();
        LambdaQueryWrapper<Payment> wrapper = Wrappers.lambdaQuery(Payment.class)
                .eq(Payment::getUserId,userId)
                .eq(StringUtils.hasText(tradeNo), Payment::getPaymentNo, tradeNo);
        List<Payment> payments = paymentMappeer.selectList(wrapper);
        return payments == null ? List.of() : payments;
    }

    /**
     * 修改订单详情
     * */
    @Override
    public void updatePayment(PaymentCreateDTO paymentCreateDTO) {
        Long userId = StpUtil.getLoginIdAsLong();
        LambdaQueryWrapper<Payment> wrapper = Wrappers.lambdaQuery(Payment.class)
                .eq(Payment::getUserId,userId)
                .eq(paymentCreateDTO.getOrderNo() != null,Payment::getOrderNo,paymentCreateDTO.getOrderNo())
                .eq(paymentCreateDTO.getReason() != null,Payment::getPaymentNo,paymentCreateDTO.getReason())
                .eq(paymentCreateDTO.getTotalAmount() != null,Payment::getPayStatus,paymentCreateDTO.getTotalAmount())
                .eq(paymentCreateDTO.getPayMethod() != null,Payment::getPayMethod,paymentCreateDTO.getPayMethod());
        int update = paymentMappeer.update(wrapper);
        if (update <= 0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }
}

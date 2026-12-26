package org.example.bs_lingxin.trade.payment.service.impl;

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

import java.util.List;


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
        BeanUtils.copyProperties(payment,paymentCreateDTO);
        int insert = paymentMappeer.insert(payment);
        if (insert <= 0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     * 支付流水分页
     * */
    @Override
    public List<Payment> selectPagePayment(PaymentPageQueryDTO paymentPageQueryDTO) {
        Long userId = StpUtil.getLoginIdAsLong();
        LambdaQueryWrapper<Payment> wrapper = Wrappers.lambdaQuery(Payment.class)
                .eq(Payment::getUserId,userId)
                .eq(paymentPageQueryDTO.getOrderNo() != null,Payment::getOrderNo,paymentPageQueryDTO.getOrderNo())
                .eq(paymentPageQueryDTO.getPaymentNo() != null,Payment::getPaymentNo,paymentPageQueryDTO.getPaymentNo())
                .eq(paymentPageQueryDTO.getPayStatus() != null,Payment::getPayStatus,paymentPageQueryDTO.getPayStatus())
                .eq(paymentPageQueryDTO.getPayMethod() != null,Payment::getPayMethod,paymentPageQueryDTO.getPayMethod());
        IPage<Payment> page = new Page<>(paymentPageQueryDTO.getCurrent(),paymentPageQueryDTO.getSize());
        IPage<Payment> paymentIPage = paymentMappeer.selectPage(page, wrapper);
        if (paymentIPage.getRecords() == null ||paymentIPage.getRecords().isEmpty()){
            throw new BusinessException(ResultCode.DATA_QUERY_FAILED);
        }
        return paymentIPage.getRecords();
    }

    /**
     * 查询支付单详情
     * */
    @Override
    public List<Payment> selectPaymentId(String tradeNo) {
        Long userId = StpUtil.getLoginIdAsLong();
        LambdaQueryWrapper<Payment> wrapper = Wrappers.lambdaQuery(Payment.class)
                .eq(Payment::getUserId,userId)
                .eq(tradeNo != null,Payment::getPaymentNo,tradeNo);
        List<Payment> payments = paymentMappeer.selectList(wrapper);
        if (payments == null || payments.isEmpty()){
            throw new BusinessException(ResultCode.DATA_QUERY_FAILED);
        }
        return payments;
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

package org.example.bs_lingxin.trade.payment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.bs_lingxin.trade.payment.entity.Payment;

@Mapper
public interface PaymentMappeer extends BaseMapper<Payment> {
}

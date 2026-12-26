package org.example.bs_lingxin.trade.payment.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import lombok.Data;
/**
 * 支付流水实体
 * 对应数据库表 payment
 * 作用：所有支付、退款财务记录，禁止物理删除，支持逻辑删除
 */
@Data
@TableName(value = "payment", autoResultMap = true)
public class Payment {

    //支付记录ID
    @TableId(type = IdType.AUTO)
    private Long id;
    //内部唯一支付流水号
    private String paymentNo;
    //关联主订单号
    private String orderNo;
    //支付用户ID
    private Long userId;
    //支付金额
    private BigDecimal payAmount;
    //WECHAT/ALIPAY/BALANCE
    private String payMethod;
    //0待付 1成功 2失败 3已退款
    private Integer payStatus;
    //微信/支付宝外部单号
    private String thirdPartyOrder;
    //支付回调原始数据，对账用
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String,Object> callbackData;
    //支付成功时间
    private LocalDateTime payTime;

    @TableLogic
    private Integer isDeleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

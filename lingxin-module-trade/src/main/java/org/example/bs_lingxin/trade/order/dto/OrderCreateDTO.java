package org.example.bs_lingxin.trade.order.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 下单入参
 *
 * 数据方向：前端 → 后端。接收前端提交的收货地址、订单备注和购物车条目 ID 列表，用于创建订单。
 */
@Data
public class OrderCreateDTO implements Serializable {
    @NotNull(message = "收货地址id不能为空")
    private Long addressId;
    private String remark;
    @NotEmpty(message = "请选择要下单的商品")
    private List<Long> cartItemIds;
    //主订单ID，精确匹配
    private Long id;
    //订单号，精确匹配
    private String orderNo;
    //下单用户ID，精确匹配
    private Long userId;
    //订单状态 0待支付 1已支付 2已发货 3完成 4取消 5售后
    private Integer orderStatus;
    //支付状态 0未付 1已付 2已退款
    private Integer payStatus;
    private BigDecimal amount;

    //下单时间 - 起（含）
    private LocalDateTime createTimeStart;
    //下单时间 - 止（含）
    private LocalDateTime createTimeEnd;
}

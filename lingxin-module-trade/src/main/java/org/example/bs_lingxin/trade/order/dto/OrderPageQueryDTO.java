package org.example.bs_lingxin.trade.order.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.example.bs_lingxin.common.dto.BasePageQueryDTO;

/**
 * 订单分页查询条件
 *
 * 数据方向：前端 → 后端（URL 查询参数）。按订单状态分页检索订单。
 */
@Data
public class OrderPageQueryDTO extends BasePageQueryDTO implements Serializable {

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

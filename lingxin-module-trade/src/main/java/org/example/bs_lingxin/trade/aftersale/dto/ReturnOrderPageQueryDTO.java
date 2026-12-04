package org.example.bs_lingxin.trade.aftersale.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import org.example.bs_lingxin.common.dto.BasePageQueryDTO;

/**
 * 售后分页查询条件
 *
 * 数据方向：前端 → 后端（URL 查询参数）。用于分页检索售后单。
 */
@Data
public class ReturnOrderPageQueryDTO extends BasePageQueryDTO implements Serializable {

    //售后单ID，精确匹配
    private Long id;
    //售后单号，精确匹配
    private String returnNo;
    //订单项ID，精确匹配
    private Long orderItemId;
    //申请用户ID，精确匹配
    private Long userId;
    //售后类型 1仅退款 2退货退款
    private Integer returnType;
    //售后状态 0待审核 1审核通过 2已退款 3已拒绝 4已关闭
    private Integer status;
    //审核管理员ID，精确匹配
    private Long auditorId;

    //提交时间 - 起（含）
    private LocalDateTime createTimeStart;
    //提交时间 - 止（含）
    private LocalDateTime createTimeEnd;
}

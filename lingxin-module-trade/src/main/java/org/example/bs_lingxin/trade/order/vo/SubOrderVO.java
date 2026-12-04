package org.example.bs_lingxin.trade.order.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.example.bs_lingxin.trade.order.entity.SubOrder;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 子订单展示对象
 *
 * 数据方向：后端 → 前端。返回给前端的子订单信息，itemList 内嵌该商家的订单明细。
 */
@Data
public class SubOrderVO implements Serializable {
    private Long id;
    private String subOrderNo;
    private Long mainOrderId;
    private Long merchantId;
    private String merchantName;
    private BigDecimal totalAmount;
    private Integer shippingStatus;
    private String logisticsNo;
    private String logisticsCompany;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime shipTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime receiveTime;
    private List<OrderItemVO> itemList;

    /**
     * 实体转 VO：isDeleted、createTime、updateTime 不外泄；merchantName 为跨表字段、itemList 由 Service 组装
     */
    public SubOrderVO(SubOrder subOrder) {
        this.id = subOrder.getId();
        this.subOrderNo = subOrder.getSubOrderNo();
        this.mainOrderId = subOrder.getMainOrderId();
        this.merchantId = subOrder.getMerchantId();
        this.totalAmount = subOrder.getTotalAmount();
        this.shippingStatus = subOrder.getShippingStatus();
        this.logisticsNo = subOrder.getLogisticsNo();
        this.logisticsCompany = subOrder.getLogisticsCompany();
        this.shipTime = subOrder.getShipTime();
        this.receiveTime = subOrder.getReceiveTime();
    }
}

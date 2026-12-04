package org.example.bs_lingxin.trade.order.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.example.bs_lingxin.trade.order.entity.MainOrder;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 主订单展示对象
 *
 * 数据方向：后端 → 前端。返回给前端的主订单信息，subOrderList 内嵌各商家的子订单。
 * addressSnapshot 以 JSON 对象形式返回，前端可直接读取收货人、电话、地址等快照字段。
 */
@Data
public class MainOrderVO implements Serializable {
    private Long id;
    private String orderNo;
    private Long userId;
    private Map<String, Object> addressSnapshot;
    private BigDecimal totalAmount;
    private BigDecimal payAmount;
    private Integer orderStatus;
    private Integer payStatus;
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime cancelTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime finishTime;
    private List<SubOrderVO> subOrderList;

    /**
     * 实体转 VO：paymentId、isDeleted、createTime、updateTime 不外泄；subOrderList 由 Service 组装
     */
    public MainOrderVO(MainOrder mainOrder) {
        this.id = mainOrder.getId();
        this.orderNo = mainOrder.getOrderNo();
        this.userId = mainOrder.getUserId();
        this.addressSnapshot = mainOrder.getAddressSnapshot();
        this.totalAmount = mainOrder.getTotalAmount();
        this.payAmount = mainOrder.getPayAmount();
        this.orderStatus = mainOrder.getOrderStatus();
        this.payStatus = mainOrder.getPayStatus();
        this.remark = mainOrder.getRemark();
        this.payTime = mainOrder.getPayTime();
        this.cancelTime = mainOrder.getCancelTime();
        this.finishTime = mainOrder.getFinishTime();
    }
}

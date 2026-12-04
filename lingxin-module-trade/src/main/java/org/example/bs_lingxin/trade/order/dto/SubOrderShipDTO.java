package org.example.bs_lingxin.trade.order.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.example.bs_lingxin.trade.order.entity.SubOrder;

import java.io.Serial;
import java.io.Serializable;

/**
 * 商家发货入参
 *
 * 数据方向：前端 → 后端。对应 POST /sub-order/{id}/ship。
 */
@Data
public class SubOrderShipDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L; //版本号

    @NotBlank(message = "快递单号不能为空")
    private String logisticsNo;

    @NotBlank(message = "快递公司不能为空")
    private String logisticsCompany;

    /**
     * DTO 转实体：只带前端传入的物流字段。
     * id 走路径参数由 Controller 传入；shippingStatus、shipTime 由 Service 写入；
     * 其余字段（mainOrderId、merchantId 等）由数据库已有记录保留。
     */
    public SubOrder toEntity() {
        SubOrder subOrder = new SubOrder();
        subOrder.setLogisticsNo(this.logisticsNo);
        subOrder.setLogisticsCompany(this.logisticsCompany);
        return subOrder;
    }
}

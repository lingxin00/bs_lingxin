package org.example.bs_lingxin.trade.cart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.bs_lingxin.trade.cart.entity.Cart;

import java.io.Serial;
import java.io.Serializable;

/**
 * 添加购物车入参
 *
 * 数据方向：前端 → 后端。userId 由 token 解析后由 Service 写入，不在入参中传递。
 * selected 为可选项：不传则新增项默认勾选(1)。
 * 同一用户同一 SKU 只保留一条记录，重复添加时累加数量。
 */
@Data
public class CartAddDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L; //版本号

    @NotNull(message = "SKU ID不能为空")
    private Long skuId;

    @NotNull(message = "购买数量不能为空")
    @Min(value = 1, message = "购买数量不能小于1")
    private Integer quantity;

    private Integer selected; //可选：1勾选 0未选中，不传默认勾选(1)

    /**
     * DTO 转实体：userId 由 Service 从 token 解析后写入；id、createTime、updateTime 由框架填充。
     * selected 未传时默认勾选(1)，避免写入 null。
     */
    public Cart toEntity() {
        Cart cart = new Cart();
        cart.setSkuId(this.skuId);
        cart.setQuantity(this.quantity);
        cart.setSelected(this.selected != null ? this.selected : 1);
        return cart;
    }
}

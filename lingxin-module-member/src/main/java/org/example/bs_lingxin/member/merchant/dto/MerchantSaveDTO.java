package org.example.bs_lingxin.member.merchant.dto;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import lombok.Data;

/**
 * 商家新增 / 超管修改入参
 *
 * 数据方向：前端 → 后端。
 */
@Data
public class MerchantSaveDTO implements Serializable {
    private Long id;
    @NotBlank(message = "登录账号不能为空")
    private String username;
    /**
     * 新增：必填；超管修改：可以不传，不传代表不修改密码
     */
    private String password;
    //店铺名称，模糊匹配
    private String merchantName;
    //商家编码，精确匹配
    private String merchantCode;
    //负责人姓名，精确匹配
    private String contactName;
    //负责人电话，精确匹配
    private String contactPhone;
    //联系邮箱，精确匹配
    private String contactEmail;
    //地址
    private String address;
    //logo图像
    private String logo;
    //描述
    private String description;
    //状态 1正常 0停用
    private Integer status;
}

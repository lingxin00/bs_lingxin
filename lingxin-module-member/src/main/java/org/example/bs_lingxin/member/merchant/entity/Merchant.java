package org.example.bs_lingxin.member.merchant.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import lombok.Data;
/**
 * 商家入驻实体
 * 对应数据库表 merchant
 * 作用：入驻食品店铺主体，商家独立登录后台管理商品订单
 */
@Data
@TableName("merchant")
public class Merchant {

    @TableId(type = IdType.AUTO)
    private Long id;
    //用户民
    private String username;
    //密码
    private String password;
    //商家名称
    private String merchantName;
    //商家编号
    private String merchantCode;
    //负责人名称
    private String contactName;
    //负责人手机号
    private String contactPhone;
    //负责人邮箱
    private String contactEmail;
    //地址
    private String address;
    //logo图像
    private String logo;
    //描述
    private String description;
    //状态 1正常 0停用
    private Integer status;

    @TableLogic
    private Integer isDeleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

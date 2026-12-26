package org.example.bs_lingxin.member.merchant.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import lombok.Data;
/**
 * 商家结算账户实体
 * 对应数据库表 settlement_account
 * 作用：商家收款银行卡/支付宝/微信，平台结算打款使用，无逻辑删除，物理删除
 */
@Data
@TableName("settlement_account")
public class SettlementAccount {

    @TableId(type = IdType.AUTO)
    private Long id;
    //商家id
    private Long merchantId;
    //开户人姓名
    private String accountName;
    //收款账号
    private String accountNumber;
    //开户行
    private String bankName;
    //账户类型
    private Integer accountType;
    //默认结算账户
    private Integer isDefault;
    //状态 1正常 0停用
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

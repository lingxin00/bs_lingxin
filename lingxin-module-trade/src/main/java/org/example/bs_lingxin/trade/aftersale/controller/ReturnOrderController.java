package org.example.bs_lingxin.trade.aftersale.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.trade.aftersale.dto.ReturnOrderAuditDTO;
import org.example.bs_lingxin.trade.aftersale.dto.ReturnOrderCreateDTO;
import org.example.bs_lingxin.trade.aftersale.dto.ReturnOrderPageQueryDTO;
import org.example.bs_lingxin.trade.aftersale.service.ReturnOrderService;
import org.example.bs_lingxin.trade.aftersale.vo.ReturnOrderVO;
import org.springframework.web.bind.annotation.*;

/** 售后单接口：发起申请、审核、退货签收及分页查询 */
@Slf4j
@RestController
@RequestMapping("/api/return-order")
public class ReturnOrderController {

    private final ReturnOrderService returnOrderService;

    public ReturnOrderController(ReturnOrderService returnOrderService) {
        this.returnOrderService = returnOrderService;
    }

    /** 发起售后申请 */
    @PostMapping("/create")
    public Result<Void> createReturnOrder(@Valid @RequestBody ReturnOrderCreateDTO returnOrderCreateDTO){
        returnOrderService.createReturnOrder(returnOrderCreateDTO);
        return Result.success();
    }

    /** 分页查询当前用户的售后单 */
    @GetMapping("/my-page")
    public Result<PageResult<ReturnOrderVO>> myPage(@Valid @ModelAttribute ReturnOrderPageQueryDTO returnOrderPageQueryDTO){
        return Result.success(returnOrderService.returnOrderPage(returnOrderPageQueryDTO).map(ReturnOrderVO::new));
    }

    /** 按 ID 查询售后单详情 */
    @GetMapping("/{id}")
    public Result<ReturnOrderVO> selectId(@PathVariable Long id){
        return Result.success(new ReturnOrderVO(returnOrderService.selectId(id)));
    }

    /** 管理员审核售后申请 */
    @PostMapping("/{id}/audit")
    public Result<Void> audit(@PathVariable Long id, @Valid @RequestBody ReturnOrderAuditDTO returnOrderAuditDTO){
        returnOrderService.ReturnOrderSelectId(id, returnOrderAuditDTO);
        return Result.success();
    }

    /** 后台分页查询售后单 */
    @GetMapping("/page")
    public Result<PageResult<ReturnOrderVO>> selectPage(@Valid @ModelAttribute ReturnOrderPageQueryDTO returnOrderPageQueryDTO){
        return Result.success(returnOrderService.returnOrderPageAdmin(returnOrderPageQueryDTO).map(ReturnOrderVO::new));
    }

    /** 商家签收退货商品并完成退款 */
    @PostMapping("/{id}/receive-goods")
    public Result<Void> returnOrderMerchant(@PathVariable Long id){
        returnOrderService.returnOrderMerchant(id);
        return Result.success();
    }
}

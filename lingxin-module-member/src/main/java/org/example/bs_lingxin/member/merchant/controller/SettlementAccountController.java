package org.example.bs_lingxin.member.merchant.controller;

import jakarta.validation.Valid;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.member.merchant.dto.SettlementAccountPageQueryDTO;
import org.example.bs_lingxin.member.merchant.dto.SettlementAccountSaveDTO;
import org.example.bs_lingxin.member.merchant.mapper.SettlementAccountMapper;
import org.example.bs_lingxin.member.merchant.service.SettlementAccountService;
import org.example.bs_lingxin.member.merchant.vo.SettlementAccountVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商家结算账户接口
 */
/** 结算账户接口：结算账户的查询、新增、修改与删除 */
@Slf4j
@RestController
@RequestMapping("/api/settlement-account")
public class SettlementAccountController {

    private final SettlementAccountService settlementAccountService;
    private final SettlementAccountMapper settlementAccountMapper;

    public SettlementAccountController(SettlementAccountService settlementAccountService,
                                       SettlementAccountMapper settlementAccountMapper) {
        this.settlementAccountService = settlementAccountService;
        this.settlementAccountMapper = settlementAccountMapper;
    }

    /**
     * 分页查询结算账户（merchantId 非必填，不传查全部）
     */
    @GetMapping("/list")
    public Result<PageResult<SettlementAccountVO>> list(@Valid @ModelAttribute SettlementAccountPageQueryDTO dto) {
        return Result.success(settlementAccountService.selectPage(dto));
    }

    /**
     * 根据商家ID查询该商家所有结算账户
     */
    @GetMapping("/getByMerchantId")
    public Result<?> getByMerchantId(@RequestParam Long merchantId) {
        List<SettlementAccountVO> byMerchantId = settlementAccountService.selectByMerchantId(merchantId);
        return Result.success(byMerchantId);
    }

    /**
     * 根据ID查询账户详情
     */
    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        SettlementAccountVO value = settlementAccountService.selectId(id);
        return Result.success(value);
    }

    /**
     * 新增结算账户
     */
    @PostMapping("/add")
    public Result<Void> add(@Valid @RequestBody SettlementAccountSaveDTO dto) {
        settlementAccountService.add(dto);
        log.info("新增结算账户成功，merchantId={}，accountType={}", dto.getMerchantId(), dto.getAccountType());
        return Result.success();
    }

    /**
     * 修改结算账户
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody SettlementAccountSaveDTO dto) {
        settlementAccountService.update(id, dto);
        log.info("修改结算账户成功，id={}", id);
        return Result.success();
    }

    /**
     * 物理删除结算账户（settlement_account 表没有 is_deleted）
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        settlementAccountService.delete(id);
        log.info("删除结算账户成功，id={}", id);
        return Result.success();
    }
}

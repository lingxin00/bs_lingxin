package org.example.bs_lingxin.trade.aftersale.service.impl;

import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.common.enums.ResultCode;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.bs_lingxin.common.exception.BusinessException;
import org.example.bs_lingxin.trade.aftersale.dto.ReturnOrderAuditDTO;
import org.example.bs_lingxin.trade.aftersale.dto.ReturnOrderCreateDTO;
import org.example.bs_lingxin.trade.aftersale.dto.ReturnOrderPageQueryDTO;
import org.example.bs_lingxin.trade.aftersale.entity.ReturnOrder;
import org.example.bs_lingxin.trade.aftersale.mapper.ReturnOrderMapper;
import org.example.bs_lingxin.trade.aftersale.service.ReturnOrderService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/** 售后单业务实现：申请、审核、签收与分页查询 */
@Service
public class ReturnOrderServiceImpl implements ReturnOrderService {

    private final ReturnOrderMapper returnOrderMapper;

    public ReturnOrderServiceImpl(ReturnOrderMapper returnOrderMapper) {
        this.returnOrderMapper = returnOrderMapper;
    }

    /**
     * 	发起售后申请
     * */
    @Override
    public void createReturnOrder(ReturnOrderCreateDTO returnOrderCreateDTO) {
        ReturnOrder returnOrder = new ReturnOrder();
        BeanUtils.copyProperties(returnOrderCreateDTO,returnOrder);
        int insert = returnOrderMapper.insert(returnOrder);
        if (insert <= 0 ){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     * 	我的售后列表：userId 强制取当前登录用户，防止越权查看他人售后单
     * */
    @Override
    public PageResult<ReturnOrder> returnOrderPage(ReturnOrderPageQueryDTO returnOrderPageQueryDTO) {
        Long userId = StpUtil.getLoginIdAsLong();
        LambdaQueryWrapper<ReturnOrder> wrapper = buildPageWrapper(returnOrderPageQueryDTO)
                .eq(ReturnOrder::getUserId, userId);
        return selectPage(returnOrderPageQueryDTO, wrapper);
    }

    /**
     * 	售后单详情
     * */
    @Override
    public ReturnOrder selectId(Long id) {
        ReturnOrder returnOrder = returnOrderMapper.selectById(id);
        if (returnOrder == null){
            throw new BusinessException(ResultCode.DATA_QUERY_FAILED);
        }
        return returnOrder;
    }

    /**
     * 	管理员审核售后
     * */
    @Override
    public void ReturnOrderSelectId(Long id, ReturnOrderAuditDTO returnOrderAuditDTO) {
        ReturnOrder returnOrder = new ReturnOrder();
        BeanUtils.copyProperties(returnOrderAuditDTO,returnOrder);
        returnOrder.setId(id);
        int i = returnOrderMapper.updateById(returnOrder);
        if (i <= 0){
            throw new BusinessException(ResultCode.OPERATION_FAILED);
        }
    }

    /**
     * 	后台售后分页：不额外限定用户，管理员可按 DTO 中的 userId 等条件筛选
     * */
    @Override
    public PageResult<ReturnOrder> returnOrderPageAdmin(ReturnOrderPageQueryDTO returnOrderPageQueryDTO) {
        LambdaQueryWrapper<ReturnOrder> wrapper = buildPageWrapper(returnOrderPageQueryDTO);
        return selectPage(returnOrderPageQueryDTO, wrapper);
    }

    /**
     * 分页查询售后单，空结果返回空页而不是抛业务异常
     */
    private PageResult<ReturnOrder> selectPage(ReturnOrderPageQueryDTO dto, LambdaQueryWrapper<ReturnOrder> wrapper) {
        final long MAX_ALLOW_PAGE = 50;
        if (dto.getCurrent() == null || dto.getCurrent() < 1) {
            throw new BusinessException(ResultCode.PAGE_INVALID);
        }
        if (dto.getSize() == null || dto.getSize() < 1) {
            throw new BusinessException(ResultCode.PAGE_SIZE_INVALID);
        }
        if (dto.getCurrent() > MAX_ALLOW_PAGE) {
            throw new BusinessException(ResultCode.PAGE_TOO_LARGE);
        }
        Page<ReturnOrder> page = new Page<>(dto.getCurrent(), dto.getSize());
        Page<ReturnOrder> result = returnOrderMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), dto.getCurrent(), dto.getSize());
    }

    /**
     * 两个分页入口共用的查询条件（不含用户维度权限限定）
     */
    private LambdaQueryWrapper<ReturnOrder> buildPageWrapper(ReturnOrderPageQueryDTO dto) {
        return Wrappers.lambdaQuery(ReturnOrder.class)
                .eq(dto.getId() != null, ReturnOrder::getId, dto.getId())
                .eq(StringUtils.hasText(dto.getReturnNo()), ReturnOrder::getReturnNo, dto.getReturnNo())
                .eq(dto.getOrderItemId() != null, ReturnOrder::getOrderItemId, dto.getOrderItemId())
                .eq(dto.getUserId() != null, ReturnOrder::getUserId, dto.getUserId())
                .eq(dto.getReturnType() != null, ReturnOrder::getReturnType, dto.getReturnType())
                .eq(dto.getStatus() != null, ReturnOrder::getStatus, dto.getStatus())
                .eq(dto.getAuditorId() != null, ReturnOrder::getAuditorId, dto.getAuditorId())
                .ge(dto.getCreateTimeStart() != null, ReturnOrder::getCreateTime, dto.getCreateTimeStart())
                .le(dto.getCreateTimeEnd() != null, ReturnOrder::getCreateTime, dto.getCreateTimeEnd())
                .orderByDesc(ReturnOrder::getCreateTime);
    }

    /**
     * 	商家签收退货商品：仅退货退款类型、审核通过后可签收，签收即完成退款
     * */
    @Override
    public void returnOrderMerchant(Long id) {
        if (id == null) {
            throw new BusinessException(ResultCode.PARAM_REQUIRED);
        }
        ReturnOrder returnOrder = returnOrderMapper.selectById(id);
        if (returnOrder == null) {
            throw new BusinessException(ResultCode.AFTER_SALE_NOT_FOUND);
        }
        if (!Integer.valueOf(2).equals(returnOrder.getReturnType())) {
            throw new BusinessException(ResultCode.AFTER_SALE_REFUND_ONLY);
        }
        if (!Integer.valueOf(1).equals(returnOrder.getStatus())) {
            throw new BusinessException(ResultCode.AFTER_SALE_STATE_INVALID);
        }
        if (returnOrder.getReceiveGoodsTime() != null) {
            throw new BusinessException(ResultCode.AFTER_SALE_ALREADY_SIGNED);
        }

        LocalDateTime now = LocalDateTime.now();
        ReturnOrder update = new ReturnOrder();
        update.setId(id);
        update.setReceiveGoodsTime(now);
        update.setStatus(2);       // 已退款（表设计无"已签收待退款"中间态）
        update.setRefundTime(now);
        int rows = returnOrderMapper.updateById(update);
        if (rows <= 0) {
            throw new BusinessException(ResultCode.OPERATION_FAILED);
        }
    }
}

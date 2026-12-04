package org.example.bs_lingxin.trade.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.example.bs_lingxin.common.exception.BusinessException;
import org.example.bs_lingxin.trade.order.dto.SubOrderShipDTO;
import org.example.bs_lingxin.trade.order.entity.SubOrder;
import org.example.bs_lingxin.trade.order.mapper.SubOrderMapper;
import org.example.bs_lingxin.trade.order.service.SubOrderService;
import org.springframework.stereotype.Service;

@Service
public class SubOrderServiceImpl implements SubOrderService {

    private final SubOrderMapper subOrderMapper;

    public SubOrderServiceImpl(SubOrderMapper subOrderMapper) {
        this.subOrderMapper = subOrderMapper;
    }

    /**
     *	商家发货
     * */
    @Override
    public void addSub(Long id, SubOrderShipDTO subOrderShipDTO) {
        SubOrder subOrder = new SubOrder();
        subOrder.setId(id);
        subOrder.setLogisticsNo(subOrderShipDTO.getLogisticsNo());
        subOrder.setLogisticsCompany(subOrderShipDTO.getLogisticsCompany());
        int insert = subOrderMapper.insert(subOrder);
        if (insert <= 0){
            throw new BusinessException("新增失败");
        }
    }

    /**
     * 查询物流信息
     * */
    @Override
    public void selectId(Long id) {
        SubOrder subOrder = subOrderMapper.selectById(id);
        if (subOrder == null){
            throw new BusinessException("查询失败");
        }
    }


    /**
     * 用户确认收货
     * */
    @Override
    public void selectIdUser(Long id) {
        SubOrder subOrder =new SubOrder();
        subOrder.setShippingStatus(2);
        LambdaQueryWrapper<SubOrder> wrapper = Wrappers.lambdaQuery(SubOrder.class)
                .eq(SubOrder::getId,id);
        int update = subOrderMapper.update(subOrder, wrapper);
        if (update <= 0){
            throw new BusinessException("收货失败");
        }
    }
}

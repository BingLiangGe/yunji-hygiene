package com.yunji.order.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.google.common.base.Optional;
import com.yunji.cabinet.domain.ScanOrderDO;
import com.yunji.common.annotation.DataScope;
import com.yunji.common.base.BaseDaoImpl;
import com.yunji.common.framework.MybatisPlusHelper;
import com.yunji.order.bo.*;
import com.yunji.order.dao.IOrderDao;
import com.yunji.order.domain.OrderDO;
import com.yunji.order.domain.OrderDetailDO;
import com.yunji.order.dto.OrderPageDTO;
import com.yunji.order.emuns.OrderStatusEnum;
import com.yunji.order.mapper.IOrderMapper;
import com.yunji.product.bo.ProductOrderBO;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/11/30 11:42
 * @description : TODO
 **/
@Repository
public class OrderDaoImpl extends BaseDaoImpl<IOrderMapper, OrderDO> implements IOrderDao {

    @Override
    @DataScope
    public List<OrderDO> orderPage(OrderPageDTO param) {
        LambdaQueryWrapper<OrderDO> query = new LambdaQueryWrapper<>();
        if (param.getEndedPayTime() != null)
            param.setEndedPayTime(param.getEndedPayTime().plusDays(1L));
        if (param.getCreateTimeE() != null)
            param.setCreateTimeE(param.getCreateTimeE().plusDays(1L));
        if (StringUtils.hasText(param.getScanCode())) {
            query.exists(
                    MybatisPlusHelper.buildExistsSql(ScanOrderDO.class, ScanOrderDO::getOrderId, OrderDO.class, OrderDO::getOrderId) +
                            MybatisPlusHelper.addExistsSql(ScanOrderDO.class, ScanOrderDO::getScanCode, param.getScanCode()));
        }
        query.eq(param.getContainerId() != null, OrderDO::getContainerId, param.getContainerId())
                .eq(param.getLocationTypeId() != null, OrderDO::getLocationTypeId, param.getLocationTypeId())
                .eq(param.getOrderStatus() != null, OrderDO::getOrderStatus, param.getOrderStatus())
                .eq(param.getSiteId() != null, OrderDO::getSiteId, param.getSiteId())
                .eq(param.getMemberId() != null, OrderDO::getMemberId, param.getMemberId())
                .eq(param.getLocationId() != null, OrderDO::getLocationId, param.getLocationId())
                .eq(param.getRefund() != null, OrderDO::getRefund, param.getRefund())
                .eq(StringUtils.hasText(param.getImei()), OrderDO::getChipImei, param.getImei())
                .like(StringUtils.hasText(param.getLocationName()), OrderDO::getLocationName, param.getLocationName())
                .like(StringUtils.hasText(param.getOrderCode()), OrderDO::getOrderCode, param.getOrderCode())
                .like(StringUtils.hasText(param.getMemberPhone()), OrderDO::getMemberPhone, param.getMemberPhone())
                .like(StringUtils.hasText(param.getMemberName()), OrderDO::getMemberName, param.getMemberName())
                .like(StringUtils.hasText(param.getContainerName()), OrderDO::getContainerName, param.getContainerName())
                .like(StringUtils.hasText(param.getSiteName()), OrderDO::getSiteName, param.getSiteName())
                .like(StringUtils.hasText(param.getAgentName()), OrderDO::getAgentName, param.getAgentName())
                .ge(param.getBeginPayTime() != null, OrderDO::getPayTime, param.getBeginPayTime())
                .le(param.getEndedPayTime() != null, OrderDO::getPayTime, param.getEndedPayTime())
                .ge(param.getCreateTimeS() != null, OrderDO::getCreateTime, param.getCreateTimeS())
                .le(param.getCreateTimeE() != null, OrderDO::getCreateTime, param.getCreateTimeE())
                .orderByDesc(OrderDO::getCreateTime);
        if (param.getProductId() != null) {
            query.exists(
                    MybatisPlusHelper.buildExistsSql(OrderDetailDO.class, OrderDetailDO::getOrderId, OrderDO.class, OrderDO::getOrderId)
                            + MybatisPlusHelper.addExistsSql(OrderDetailDO.class, OrderDetailDO::getProductId, param.getProductId()));

        }
        if (param.isExport())
            return list(query);
        return pageList(param, query);
    }

    @Override
    public boolean existsBySiteIds(List<Long> siteIds) {
        return lambdaQuery().in(OrderDO::getSiteId, siteIds).exists();
    }

    @Override
    public List<OrderDO> orderListByMember(ListOrderMemberBO memberBO) {
        LambdaQueryWrapper<OrderDO> query = new LambdaQueryWrapper<>();
        query.in(!CollectionUtils.isEmpty(memberBO.getOrderStatusList()), OrderDO::getOrderStatus, memberBO.getOrderStatusList())
                .eq(memberBO.getRefund() != null, OrderDO::getRefund, memberBO.getRefund())
                .eq(OrderDO::getMemberId, memberBO.getMemberId())
                .eq(memberBO.getSiteId() != null, OrderDO::getSiteId, memberBO.getSiteId())
                .eq(memberBO.getLocationId() != null, OrderDO::getLocationId, memberBO.getLocationId())
                .eq(OrderDO::getReadStatus, memberBO.getReadStatus()).orderByDesc(OrderDO::getCreateTime);
        return pageList(memberBO, query);
    }

    @Override
    public boolean existsQrcodeOrder(GetOrderQrcodeBO bo) {
        return lambdaQuery().eq(OrderDO::getQrCode, bo.getQrCode())
                // .eq(OrderDO::getOrdinal, bo.getOrdinal())
                .eq(OrderDO::getMemberId, bo.getMemberId())
                .eq(OrderDO::getOrderStatus, bo.getOrderStatus())
                .exists();
    }


    @Override
    public Long getOrderIdByQrcode(GetOrderQrcodeBO bo) {
        LambdaQueryWrapper<OrderDO> q = new LambdaQueryWrapper<>();
        q.eq(OrderDO::getQrCode, bo.getQrCode())
                //.eq(OrderDO::getOrdinal, bo.getOrdinal())
                .eq(OrderDO::getMemberId, bo.getMemberId())
                .eq(OrderDO::getOrderStatus, bo.getOrderStatus());
        return Optional.fromNullable(getOne(q)).transform(OrderDO::getOrderId).orNull();
    }

    @Override
    public Integer countProductOrderSale(ProductOrderBO bo) {
        return lambdaQuery()
                //  .eq(BeanUtils.isNotNull(bo.getProductId()),OrderDO::getProductId,bo.getProductId())
                .in(OrderDO::getOrderStatus, OrderStatusEnum.PAY_SUCCESS.getCode()).count().intValue();
    }

    @Override
    public Long getOrderId(ExistsOrderBO build) {
        LambdaQueryWrapper<OrderDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderDO::getOrderStatus, build.getOrderStatus())
                .eq(OrderDO::getContainerId, build.getContainerId())
                .eq(OrderDO::getMemberId, build.getMemberId());
        return Optional.fromNullable(getOne(wrapper)).transform(OrderDO::getOrderId).orNull();
    }


    @Override
    public boolean existsOrder(ExistsOrderBO existsOrderBO) {
        return lambdaQuery()
                .eq(existsOrderBO.getMemberId() != null, OrderDO::getMemberId, existsOrderBO.getMemberId())
                .in(existsOrderBO.getStatusList() != null, OrderDO::getOrderStatus, existsOrderBO.getStatusList())
                .eq(existsOrderBO.getAgentId() != null, OrderDO::getAgentId, existsOrderBO.getAgentId())
                .eq(existsOrderBO.getContainerId() != null, OrderDO::getContainerId, existsOrderBO.getContainerId())
                .eq(existsOrderBO.getOrderStatus() != null, OrderDO::getOrderStatus, existsOrderBO.getOrderStatus())
                .exists();
    }

    @Override
    public OrderDO getOrderByCode(String orderCode) {
        return lambdaQuery().eq(OrderDO::getOrderCode, orderCode).one();
    }


    @Override
    public List<OrderDO> listStatusOrder(List<Integer> statusList) {
        return lambdaQuery().select(OrderDO::getOrderId, OrderDO::getCreateTime).in(OrderDO::getOrderStatus, statusList).list();
    }

    @Override
    public List<OrderDO> listScaleOrder(ListScaleOrderBO bo) {
        return lambdaQuery().select(OrderDO::getOrderId, OrderDO::getOrderCode,
                        OrderDO::getOrderStatus, OrderDO::getCreateTime, OrderDO::getPayCode, OrderDO::getOpenId,
                        OrderDO::getSiteId, OrderDO::getAgentId, OrderDO::getFrozen)
                .eq(OrderDO::getFrozen, bo.getFrozen()).eq(OrderDO::getOrderStatus, bo.getOrderStatus())
                .in(!CollectionUtils.isEmpty(bo.getOrderCodes()), OrderDO::getOrderCode, bo.getOrderCodes())
                .le(OrderDO::getCreateTime, bo.getTime()).list();
    }

    @Override
    public List<OrderDO> listDeliveryOrder(ListDeliveryOrderBO bo) {
        return lambdaQuery().select(OrderDO::getOrderId, OrderDO::getOrderCode, OrderDO::getOrderStatus,
                        OrderDO::getCreateTime, OrderDO::getPayCode, OrderDO::getOpenId)
                .eq(OrderDO::getSendProduct, bo.getSendProduct()).eq(OrderDO::getOrderStatus, bo.getOrderStatus())
                .le(OrderDO::getCreateTime, bo.getTime()).list();
    }

    @Override
    public boolean updateOrderStatus(OrderModifyStatusBO bo) {
        return modifyStatusById(bo, OrderDO::getOrderId, OrderDO::getOrderStatus);
    }
}

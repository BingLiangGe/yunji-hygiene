package com.yunji.order.command.retund.impl;

import com.google.common.collect.Lists;
import com.yunji.cabinet.device.ContainerTypeEnum;
import com.yunji.cabinet.domain.ContainerDO;
import com.yunji.cabinet.dto.ContainerCellDTO;
import com.yunji.cabinet.event.ContainerCellUpdateEvent;
import com.yunji.common.constant.LogicCode;
import com.yunji.common.enums.business.StorageStatus;
import com.yunji.common.event.SpringEventBus;
import com.yunji.common.event.entity.EventData;
import com.yunji.common.trade.entity.dto.ApiResponseDTO;
import com.yunji.common.utils.JsonUtil;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.order.command.retund.AbsRefundCommand;
import com.yunji.order.domain.OrderDO;
import com.yunji.order.domain.RefundDO;
import com.yunji.order.domain.RefundDetailDO;
import com.yunji.order.dto.cmd.RefundFinishCommandDTO;
import com.yunji.order.event.OrderRefundScaleEvent;
import com.yunji.storage.dto.StorageProductDTO;
import com.yunji.storage.enums.StorageBusinessType;
import com.yunji.storage.event.StockStatusEvent;
import com.yunji.storage.event.StorageQuantityEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : peter-zhu
 * @date : 2025/3/28 11:24
 * @description : TODO
 **/
@Component
@Slf4j
public class RefundFinishCommand extends AbsRefundCommand<RefundFinishCommandDTO, Boolean> {
    @Override
    public Boolean execute(RefundFinishCommandDTO cmd) {
        ApiResponseDTO wechatCallback = cmd.getCallbackDTO();
        RefundDO refundDO = cmd.getRefundDO();
        RefundDO update = new RefundDO();
        update.setRefundId(refundDO.getRefundId());
        update.setFinishTime(new Date());
        update.setApplyStatus(cmd.getNewStatus().getCode());
        String wechatCode = wechatCallback.getApiCode();
        update.setApiTime(wechatCallback.getApiTime());
        update.setApiCode(wechatCode);
        if (refundDO.getWholeRefund() == 1)
            orderConsumer.backCoupon(refundDO.getOrderId());
        // 退款分润事件
        SpringEventBus.getInstance().publish(new EventData<>(new OrderRefundScaleEvent(refundDO, wechatCode, wechatCallback.getApiTime())));
        // 修改库存状态事件
        if (refundDO.getAuditBackStock() != null && BeanUtils.equals(refundDO.getAuditBackStock(), LogicCode.YES, 2)) {
            SpringEventBus.getInstance().publishAsync(new EventData<>(
                    new StockStatusEvent(refundDO.getOrderId(), refundDO.getOrderCode(),
                            StorageBusinessType.SALES_BUSINESS.getCode(), StorageStatus.CANCEL_STORAGE.getCode())));
            // 发库存事件
            List<StorageProductDTO> storageProductList = new ArrayList<>();
            List<RefundDetailDO> detailDOS = refundService.detailListByRid(refundDO.getRefundId());
            if (refundDO.getAuditBackStock().equals(LogicCode.YES)) {
                storageProductList = detailDOS.stream().map(a -> {
                    StorageProductDTO detail = new StorageProductDTO();
                    detail.setUsableStock(BigDecimal.valueOf(a.getRefundNums()));
                    detail.setAllStock(BigDecimal.valueOf(a.getRefundNums()));
                    detail.setProductId(a.getProductId());
                    return detail;
                }).collect(Collectors.toList());
            } else if (refundDO.getAuditBackStock().equals(2)) {
                storageProductList = detailDOS.stream().map(a -> {
                    StorageProductDTO detail = new StorageProductDTO();
                    detail.setFrozenStock(BigDecimal.valueOf(a.getRefundNums()));
                    detail.setAllStock(BigDecimal.valueOf(a.getRefundNums()));
                    detail.setProductId(a.getProductId());
                    return detail;
                }).collect(Collectors.toList());
                OrderDO order = orderService.getOrderById(refundDO.getOrderId());
                if (!ContainerTypeEnum.HYGIENE.getTypeCode().equals(order.getContainerType()))
                    SpringEventBus.getInstance().publish(new EventData<>(new ContainerCellUpdateEvent(
                            Lists.newArrayList(new ContainerDO(order.getContainerId(),
                                    Lists.newArrayList(new ContainerCellDTO(1, order.getProductNums()))))
                    )));
            }
            log.info("RefundFinishCommand execute:{}", JsonUtil.toJsonString(storageProductList));
            SpringEventBus.getInstance().publishAsync(new EventData<>(new StorageQuantityEvent(refundDO.getBelongId(), storageProductList)));
        }
        return refundService.updateRefund(update);
    }
}

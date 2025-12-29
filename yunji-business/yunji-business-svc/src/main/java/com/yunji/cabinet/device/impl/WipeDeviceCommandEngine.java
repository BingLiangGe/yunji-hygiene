package com.yunji.cabinet.device.impl;

import com.google.common.collect.Lists;
import com.yunji.cabinet.bo.CapacityQuantityBO;
import com.yunji.cabinet.bo.CommonDeviceInfoBO;
import com.yunji.cabinet.cache.CabinetCache;
import com.yunji.cabinet.context.calculate.CabinetCalculate;
import com.yunji.cabinet.device.*;
import com.yunji.cabinet.device.factory.DeviceStrategyFactory;
import com.yunji.cabinet.domain.DeviceEventDO;
import com.yunji.cabinet.dto.device.DeviceCommandDTO;
import com.yunji.cabinet.dto.device.DeviceShoppingDTO;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.exception.device.DeviceErrorEnum;
import com.yunji.common.exception.device.DeviceException;
import com.yunji.common.model.cache.ContainerTypeCacheDTO;
import com.yunji.common.utils.JsonUtil;
import com.yunji.hygiene.entity.dto.DeviceDetailInfoDTO;
import com.yunji.hygiene.entity.dto.WipeDeviceInfoDTO;
import com.yunji.order.domain.OrderDetailDO;
import com.yunji.order.dto.OrderOrdinalDTO;
import com.yunji.product.cache.ProductCache;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component(DeviceStrategyFactory.WIPE)
public class WipeDeviceCommandEngine extends DeviceCommandEngine {

    private static final Logger log = LoggerFactory.getLogger(WipeDeviceCommandEngine.class);

    @Override
    public String getTypeCode() {
        return ContainerTypeEnum.WIPE.getTypeCode();
    }

    @Override
    public Integer getRssi(String imei) {
        WipeDeviceInfoDTO newest = DeviceSpinService.getNewest(imei, getTypeCode());
        if (newest != null)
            return newest.getRssi();
        else
            throw new DeviceException(DeviceErrorEnum.CHECKED_202509, imei);
    }

    @Override
    public List<Integer> topInfraredTest(String imei) {
        ContainerTypeCacheDTO containerType = CabinetCache.getContainerType(getTypeCode());
        WipeDeviceInfoDTO newest = DeviceSpinService.getNewest(imei, getTypeCode());
        if (newest != null)
            return Lists.newArrayList(containerType.getTypeHeight().intValue() - newest.getDistance());
        else
            throw new DeviceException(DeviceErrorEnum.CHECKED_202506, imei);
    }

    @Override
    public CommonDeviceInfoBO getDeviceInfo(DeviceEventDO data) {
        return new CommonDeviceInfoBO(JsonUtil.readValue(data.getBeforeCmd(), WipeDeviceInfoDTO.class),
                JsonUtil.readValue(data.getAfterCmd(), WipeDeviceInfoDTO.class));
    }

    @Override
    public List<OrderOrdinalDTO> getProductNums(String imei) {
        return new ArrayList<>();
    }

    @Override
    public Boolean shippingTest(String imei) {
        return DeviceCommandEngine.executeCommand(new DeviceCommandDTO(DeviceEventEnum.FACTORY_TEST.name(),
                DeviceCommandEnum.OPEN_SHIPPING.name(), imei, Lists.newArrayList(new DeviceShoppingDTO(1, 1))));
    }

    @Override
    public boolean isLock(String imei) {
        log.info("WipeDeviceCommandEngine isLock imei:{}", imei);
        WipeDeviceInfoDTO info = (WipeDeviceInfoDTO) DeviceInfoCache.getInfo(imei);
        log.info("WipeDeviceCommandEngine isLock WipeDeviceInfoDTO:{}", info);
        Assert.isTrue(info != null, "硬件未上报数据");
        log.info("WipeDeviceCommandEngine isLock info:{}", JsonUtil.toJsonString(info));
        return info.getLockStatus() == 1 && info.getSleepStatus() == 0;
    }

    @Override
    public Integer getProductCeiling(String typeCode, Long productId) {
        ContainerTypeCacheDTO type = CabinetCache.getContainerType(typeCode);
        BigDecimal typeHeight = type.getTypeHeight();
        BigDecimal bottomHeight = ProductCache.getBottomHeight(productId);
        return CabinetCalculate.getQuantityByHeightDecimal(CapacityQuantityBO.builder().distance(typeHeight.subtract(bottomHeight).intValue()).productId(productId).build()).intValue();
    }

    @Override
    public void orderPayValidate(String imei, List<OrderDetailDO> orderDetails) {
        List<DeviceDetailInfoDTO> detailList = DeviceInfoCache.getInfo(imei).getInfoList();
        DeviceDetailInfoDTO detail = detailList.stream().findFirst().orElse(null);
        OrderDetailDO orderDetailDO = orderDetails.stream().findFirst().orElse(null);
        if (detail != null && orderDetailDO != null) {
            if (orderDetailDO.getProductNums() < 1)
                throw new ServiceException("商品剩余数量不足1");
            if (detail.getQuantityAvailable() != 1) {
                String errorMsg = "支付失败,订单号:" + orderDetailDO.getOrderCode() + ",imei:" + imei +
                        ",商品:" + orderDetailDO.getProductName()
                        + ",系统记录商品当前数量：" + detail.getProductQuantity()
                        + ",实际容器中数量不够,购买数量" + orderDetailDO.getProductNums() + ",原因：底部红外检测没有货物";
                throw new ServiceException("商品不足！请选择其他设备购买，谢谢！");
            }
        } else
            throw new ServiceException("orderPayValidate 数据异常");
    }
}

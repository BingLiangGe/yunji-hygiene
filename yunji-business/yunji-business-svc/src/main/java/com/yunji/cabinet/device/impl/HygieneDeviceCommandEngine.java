package com.yunji.cabinet.device.impl;

import com.google.common.collect.Lists;
import com.yunji.cabinet.bo.CapacityCeilingBO;
import com.yunji.cabinet.bo.CapacityQuantityBO;
import com.yunji.cabinet.bo.CommonDeviceInfoBO;
import com.yunji.cabinet.cache.CabinetCache;
import com.yunji.cabinet.context.calculate.CabinetCalculate;
import com.yunji.cabinet.device.*;
import com.yunji.cabinet.device.factory.DeviceStrategyFactory;
import com.yunji.cabinet.domain.ContainerCell;
import com.yunji.cabinet.domain.DeviceEventDO;
import com.yunji.cabinet.dto.device.DeviceCommandDTO;
import com.yunji.cabinet.dto.device.DeviceShoppingDTO;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.exception.device.DeviceErrorEnum;
import com.yunji.common.exception.device.DeviceException;
import com.yunji.common.model.cache.CabinetCacheDTO;
import com.yunji.common.model.cache.ContainerTypeCacheDTO;
import com.yunji.common.utils.ConvertDataUtil;
import com.yunji.common.utils.JsonUtil;
import com.yunji.hygiene.entity.dto.DeviceDetailInfoDTO;
import com.yunji.hygiene.entity.dto.HygieneInfoDTO;
import com.yunji.order.domain.OrderDetailDO;
import com.yunji.order.dto.OrderOrdinalDTO;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component(DeviceStrategyFactory.HYGIENE)
public class HygieneDeviceCommandEngine extends DeviceCommandEngine {

    @Override
    public String getTypeCode() {
        return ContainerTypeEnum.HYGIENE.getTypeCode();
    }

    /**
     * 获取设备信号强度 RSSI（Received Signal Strength Indicator）
     *
     * 业务含义：
     * - RSSI 用于衡量设备与基站/网络的信号强弱（一般是负数：-50 比 -90 信号更强）
     * - 常见使用场景：工厂测试、现场排障、判断设备网络质量、定位“离线/弱网”的原因
     *
     * 数据来源（按你当前实现）：
     * - 并不是实时去设备侧发 ping/指令获取
     * - 而是从 DeviceSpinService 中取“最新一条设备上报/采集的状态快照”
     *   （可能来自：设备周期上报、服务端轮询、MQTT/TCP 上报落库/缓存等）
     *
     * 注意事项：
     * - 这里拿的是“最新值 newest”，如果设备很久没上报，可能拿到的是旧数据
     * - 是否需要校验数据新鲜度（例如：必须是 1分钟内的数据）要看业务要求
     *
     * @param imei 设备唯一标识（芯片 IMEI/设备IMEI）
     * @return RSSI 信号强度值（通常为 Integer；值越接近 0 信号越强，）
     * @throws DeviceException 当无法获取设备最新状态（newest == null）时抛出设备异常
     */
    @Override
    public Integer getRssi(String imei) {

        /**
         * 【1】获取该设备“最新一条”状态数据（快照）
         *
         * DeviceSpinService.getNewest(imei, getTypeCode()) 的典型职责（推断）：
         * - 根据 imei + 设备类型 typeCode 找到设备最新上报的数据
         * - 数据对象是 HygieneInfoDTO（说明这是“湿厕纸/卫生设备”类型的数据结构）
         *
         * 为什么要传 getTypeCode()：
         * - 你们系统可能支持多种柜子/设备类型（湿纸巾柜、湿厕纸机等）
         * - 不同类型的数据表/缓存 key/解析方式可能不同，所以需要 typeCode 来路由
         *
         * 可能的数据来源：
         * - Redis 缓存（实时性更强）
         * - 内存缓存（本机）
         * - 数据库最新记录（实时性较弱）
         * - 消息流/时序库（InfluxDB/TDengine 等）
         *
         * 潜在风险点：
         * - imei 为空/非法：getNewest 可能返回 null 或抛异常（你这里没做入参校验）
         * - 设备长时间离线：newest 可能为 null（没有任何最新数据）
         */
        HygieneInfoDTO newest = DeviceSpinService.getNewest(imei, getTypeCode());

        /**
         * 【2】判空：有最新数据 -> 直接返回 RSSI
         *
         * newest.getRssi() 的含义：
         * - 取 HygieneInfoDTO 里的 rssi 字段
         * - rssi 一般是 Integer，可能为负值
         *
         * 注意：
         * - 这里没有判 newest.getRssi() 是否为 null
         *   如果 DTO 存在但 rssi 字段没上报/为空，可能返回 null（调用方要能接受）
         * - 如果你希望“RSSI 必须有值”，可以再加一层判空并抛更明确异常
         */
        if (newest != null)
            return newest.getRssi();
        else
        /**
         * 【3】没有最新数据 -> 抛出设备异常
         *
         * 抛异常的目的：
         * - 明确告诉上层：当前无法获取该 imei 的 RSSI
         * - 上层通常会捕获 DeviceException 并返回统一错误响应
         *
         * DeviceErrorEnum.CHECKED_202509（根据命名推断）可能表达：
         * - 设备未检测到最新状态 / 设备状态不存在 / 设备未上报 / 设备离线导致无数据
         *
         * 这里把 imei 作为异常参数传入：
         * - 方便日志定位是哪台设备
         * - 方便前端/工厂测试人员排查
         *
         * 业务上的典型触发原因：
         * - 设备刚激活，还没上报第一条状态
         * - 设备离线很久，缓存被淘汰
         * - 设备类型 typeCode 不匹配，导致查不到数据
         * - imei 写错/设备不存在
         */
            throw new DeviceException(DeviceErrorEnum.CHECKED_202509, imei);
    }

    @Override
    public List<Integer> topInfraredTest(String imei) {
        ContainerTypeCacheDTO containerType = CabinetCache.getContainerType(getTypeCode());
        HygieneInfoDTO newest = DeviceSpinService.getNewest(imei, containerType.getTypeCode());
        if (newest != null) {
            List<DeviceDetailInfoDTO> infoList = newest.getInfoList();
            List<Integer> list = new ArrayList<>();
            for (DeviceDetailInfoDTO infoDTO : infoList) {
                list.add(containerType.getTypeHeight().intValue() - infoDTO.getDistance());
            }
            return list;
        } else
            throw new DeviceException(DeviceErrorEnum.CHECKED_202506, imei);
    }

    @Override
    public CommonDeviceInfoBO getDeviceInfo(DeviceEventDO deviceEventDO) {
        return new CommonDeviceInfoBO(JsonUtil.readValue(deviceEventDO.getBeforeCmd(), HygieneInfoDTO.class),
                JsonUtil.readValue(deviceEventDO.getAfterCmd(), HygieneInfoDTO.class));
    }

    @Override
    public List<OrderOrdinalDTO> getProductNums(String imei) {
        Map<Integer, Long> cellMap = getCellMap(imei);
        HygieneInfoDTO info = (HygieneInfoDTO) DeviceInfoCache.getInfo(imei);
        List<DeviceDetailInfoDTO> infoList = info.getInfoList();
        List<OrderOrdinalDTO> detailList = new ArrayList<>();
        for (DeviceDetailInfoDTO infoDTO : infoList) {
            OrderOrdinalDTO dto = new OrderOrdinalDTO();
            Long productId = cellMap.get(infoDTO.getOrdinal());
            Integer distance = infoDTO.getDistance();
            Integer quantity = infoDTO.getQuantityAvailable() == 0 ? 0 :
                    CabinetCalculate.getQuantityByHeightDecimal(CapacityQuantityBO.builder().distance(distance).productId(productId).build()).intValue();
            dto.setOrdinal(infoDTO.getOrdinal());
            dto.setProductNums(quantity);
            detailList.add(dto);
        }
        return detailList;
    }

    @Override
    public Boolean shippingTest(String imei) {
        return DeviceCommandEngine.executeCommand(new DeviceCommandDTO(DeviceEventEnum.FACTORY_TEST.name(),
                DeviceCommandEnum.OPEN_SHIPPING.name(), imei, Lists.newArrayList(new DeviceShoppingDTO(1, 1),
                new DeviceShoppingDTO(2, 1), new DeviceShoppingDTO(3, 1), new DeviceShoppingDTO(4, 1)
                , new DeviceShoppingDTO(5, 1), new DeviceShoppingDTO(6, 1))));
    }

    @Override
    public boolean isLock(String imei) {
        HygieneInfoDTO info = (HygieneInfoDTO) DeviceInfoCache.getInfo(imei);
        return info != null && info.getLockStatus() == 1;
    }

    @Override
    public Integer getProductCeiling(String typeCode, Long productId) {
        return CabinetCalculate.getCapacityCeiling(new CapacityCeilingBO(typeCode, productId));
    }

    private Map<Integer, Long> getCellMap(String imei) {
        CabinetCacheDTO cabinet = CabinetCache.getCabinet(imei);
        List<ContainerCell> cellList = CabinetCache.getCellList(cabinet.getContainerId());
        // 格子所代表的商品MAP
        return ConvertDataUtil.list2KeyValueMap(cellList, ContainerCell::getOrdinal, ContainerCell::getProductId);
    }

    @Override
    public void orderPayValidate(String imei, List<OrderDetailDO> orderDetails) {
        List<DeviceDetailInfoDTO> detailList = DeviceInfoCache.getInfo(imei).getInfoList();
        Map<Long, Integer> numMap = detailList.stream().collect(Collectors.groupingBy(DeviceDetailInfoDTO::getProductId,
                Collectors.summingInt(DeviceDetailInfoDTO::getProductQuantity)));
        for (OrderDetailDO orderDetail : orderDetails) {
            Integer pNum = numMap.get(orderDetail.getProductId());
            if (orderDetail.getProductNums() > pNum) {
                String errorMsg = "支付失败,订单号:" + orderDetail.getOrderCode() + ",商品:" + orderDetail.getProductName()
                        + "数量不够,购买数量" + orderDetail.getProductNums() + "货柜记录的数量" + pNum;
                throw new ServiceException(errorMsg);
            }
        }
    }
}

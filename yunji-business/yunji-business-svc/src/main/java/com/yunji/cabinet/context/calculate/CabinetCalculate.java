package com.yunji.cabinet.context.calculate;

import com.yunji.base.cache.BaseCache;
import com.yunji.cabinet.bo.CapacityCeilingBO;
import com.yunji.cabinet.bo.CapacityQuantityBO;
import com.yunji.cabinet.device.DeviceInfoCache;
import com.yunji.cabinet.domain.ContainerCell;
import com.yunji.cabinet.dto.device.DeviceCellDetailDTO;
import com.yunji.common.constant.Constants;
import com.yunji.common.model.cache.ProductCacheDTO;
import com.yunji.common.utils.ConvertDataUtil;
import com.yunji.common.utils.DecimalUtils;
import com.yunji.hygiene.entity.dto.DeviceDetailInfoDTO;
import com.yunji.hygiene.entity.dto.DeviceInfoDTO;
import com.yunji.product.cache.ProductCache;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.Map;

@Slf4j
public class CabinetCalculate {
    public static Integer getDeviceNum(int num, Integer quantityAvailable) {
        log.info("计算设备数量，num: {}, quantityAvailable: {}", num, quantityAvailable);

        boolean rs = quantityAvailable != null && quantityAvailable == 1;
        // 如果通道的商品数量大于1 就减去1 如果=1就不减
        num = num > 1 ? num - 1 : num;
        num = rs ? num : 0;

        log.info("最终设备数量: {}", num);
        return num;
    }

    public static BigDecimal getProductHeight(Long productId) {
        log.info("获取产品高度，productId: {}", productId);
        ProductCacheDTO product = ProductCache.getProduct(productId);
        BigDecimal productHeight = product.getProductHeight();
        log.info("获取到的产品高度: {}", productHeight);
        return productHeight;
    }

    public static Integer getCapacityCeiling(CapacityCeilingBO bo) {
        log.info("获取容量上限，bo: {}", bo);
        // 这里的注释代码可以按需开启
        //ContainerTypeCacheDTO containerType = CabinetCache.getContainerType(bo.getTypeCode());
        //BigDecimal typeHeight = containerType.getTypeHeight();
        //Long productId = bo.getProductId();
        //log.info("容器类型高度: {}, 产品ID: {}", typeHeight, productId);
        return BaseCache.getCellingQuantity(bo.getProductId(), bo.getTypeCode());
    }

    public static BigDecimal getQuantityByHeightDecimal(CapacityQuantityBO bo) {
        log.info("计算容量数量，bo: {}", bo);
        BigDecimal distance = BigDecimal.valueOf(bo.getDistance());
        Long productId = bo.getProductId();
        BigDecimal productHeight = getProductHeight(productId);
        BigDecimal quantity = distance.add(Constants.PRODUCT_DIFFER_VALUE).divide(productHeight, 0, RoundingMode.DOWN);
        log.info("计算结果：distance: {}, productHeight: {}, quantity: {}", distance, productHeight, quantity);
        return quantity;
    }

    public static DeviceCellDetailDTO getEventQuantity(ContainerCell cell, Integer distance, BigDecimal typeHeight, ProductCacheDTO p) {
        log.info("获取事件数量，cell: {}, distance: {}, typeHeight: {}, product: {}", cell, distance, typeHeight, p);

        BigDecimal quantity = BigDecimal.ZERO;
        if (distance != null) {
            quantity = getQuantityByHeightDecimal(CapacityQuantityBO.builder().distance(typeHeight.intValue() - distance).productId(cell.getProductId()).build());
        }
        log.info("计算后的数量: {}", quantity.intValue());
        return new DeviceCellDetailDTO(cell.getOrdinal(), p, quantity.intValue());
    }

    /**
     * 根据设备 IMEI 获取“货道序号 -> 货道详情(库存/数量等)”的映射表
     *
     * 返回值说明：
     * - key：ordinal（货道/格子序号，通常从1开始）
     * - value：DeviceDetailInfoDTO（包含该货道库存 productQuantity 等信息）
     *
     * 典型用途：
     * - 商品列表页设置每个商品的最大可购买数量（maxSaleNums）
     * - 出货/下单前校验库存
     */
    public static Map<Integer, DeviceDetailInfoDTO> getNumMap(String imei) {

        // 【日志-开始】打印入参IMEI，便于定位是哪台设备
        log.info("【CabinetCalculate#getNumMap】开始获取设备数量映射，IMEI={}", imei);

        // 【1】从缓存获取设备信息（DeviceInfoDTO 通常包含 infoList：各货道详情列表）
        // - 这里一般来自 Redis/本地缓存/内存映射
        // - 如果设备刚入库/刚上线，缓存可能还没同步，可能返回 null
        DeviceInfoDTO info = DeviceInfoCache.getInfo(imei);

        // 【2】缓存未命中：记录告警日志并返回空Map（避免后续NPE）
        if (info == null) {
            log.warn("【CabinetCalculate#getNumMap】未找到设备信息（缓存未命中或设备未入库），IMEI={}", imei);
            return Collections.emptyMap();
        }

        // 【3】将 infoList（列表）转换为 Map：key=ordinal（货道序号）
        // ConvertDataUtil.list2Map(list, keyExtractor)：
        // - 遍历列表，把每个元素按 keyExtractor 提取 key 放入 Map
        // ⚠️注意：如果 ordinal 重复，具体覆盖策略取决于 list2Map 的实现（可能后者覆盖前者）
        int size = (info.getInfoList() == null) ? 0 : info.getInfoList().size();
        log.info("【CabinetCalculate#getNumMap】设备信息获取成功，IMEI={}, infoList数量={}", imei, size);

        Map<Integer, DeviceDetailInfoDTO> numMap =
                ConvertDataUtil.list2Map(info.getInfoList(), DeviceDetailInfoDTO::getOrdinal);

        // 【日志-结果】打印映射数量，避免日志太大（如需看全量可临时打开下一行）
        log.info("【CabinetCalculate#getNumMap】设备数量映射构建完成，IMEI={}, 映射条数={}", imei, numMap.size());
        // log.info("【CabinetCalculate#getNumMap】设备数量映射明细，IMEI={}, numMap={}", imei, JsonUtil.toJsonString(numMap));

        return numMap;
    }

}


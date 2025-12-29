package com.yunji.cabinet.device;

import com.yunji.common.exception.device.DeviceErrorEnum;
import com.yunji.common.exception.device.DeviceException;
import com.yunji.common.utils.JsonUtil;
import com.yunji.hygiene.entity.dto.DeviceDetailInfoDTO;
import com.yunji.hygiene.entity.dto.HygieneInfoDTO;
import com.yunji.hygiene.entity.dto.WipeDeviceInfoDTO;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.function.Function;

/**
 * @author : peter-zhu
 * @date : 2025/2/8 15:18
 * @description : 自旋获取设备最新状态
 **/
@Slf4j
public class DeviceSpinService {

    private static final int SPIN_TIMES = 40;
    private static final int SPIN_INTERVAL = 500;

    public static <T> void validateCargoStatus(String imei, String typeCode) {
        T status = getStatus(imei, typeCode);
        if (status == null)
            throw new DeviceException(DeviceErrorEnum.CHECKED_202507, imei);
        if (status instanceof WipeDeviceInfoDTO) {
            WipeDeviceInfoDTO b = (WipeDeviceInfoDTO) status;
            if (b.getInLimitStatus().equals(0) || b.getLockStatus().equals(0))
                throw new DeviceException(DeviceErrorEnum.CHECKED_202507, imei);
        } else if (status instanceof HygieneInfoDTO) {
            HygieneInfoDTO b = (HygieneInfoDTO) status;
            if (b.getLockStatus().equals(0)) {
                throw new DeviceException(DeviceErrorEnum.CHECKED_202507, imei);
            }
        }
        log.info("DeviceSpinService validateCargoStatus getStatus={}", JsonUtil.toJsonString(status));
    }

    public static <T> void validateShopStatus(String imei, String typeCode) {
        T status = getStatus(imei, typeCode);
        if (status == null)
            throw new DeviceException(DeviceErrorEnum.CHECKED_202507, imei);
        if (status instanceof WipeDeviceInfoDTO) {
            WipeDeviceInfoDTO b = (WipeDeviceInfoDTO) status;
            if (b.getInLimitStatus().equals(0) || b.getLockStatus().equals(0))
                throw new DeviceException(DeviceErrorEnum.CHECKED_202507, imei);
        } else if (status instanceof HygieneInfoDTO) {
            HygieneInfoDTO b = (HygieneInfoDTO) status;
            if (b.getLockStatus().equals(0)) {
                throw new DeviceException(DeviceErrorEnum.CHECKED_202507, imei);
            }
            for (DeviceDetailInfoDTO deviceDetail : b.getInfoList()) {
                if (deviceDetail.getMotorStatus().equals(0)) {
                    throw new DeviceException(DeviceErrorEnum.CHECKED_202510, deviceDetail.getOrdinal(), imei);
                }
            }
        }
        log.info("DeviceSpinService validateShopStatus getStatus={}", JsonUtil.toJsonString(status));
    }

    public static <T> T getStatus(String imei, String typeCode) {
        return spinGet(imei, a -> {
            if (a == null)
                return false;
            if (a instanceof WipeDeviceInfoDTO) {
                WipeDeviceInfoDTO b = (WipeDeviceInfoDTO) a;
                return b.getInLimitStatus().equals(1) && b.getLockStatus().equals(1);
            } else if (a instanceof HygieneInfoDTO) {
                HygieneInfoDTO b = (HygieneInfoDTO) a;
                return b.getLockStatus().equals(1);
            }
            return true;
        }, ContainerTypeEnum.getClass(typeCode));
    }

    /**
     * 获取设备“最新一条”数据快照（Newest Snapshot）
     *
     * 业务语义：
     * - 该方法用于拿到某个设备（imei）的最新状态数据（例如 HygieneInfoDTO 中包含 rssi、电压、门状态等）
     * - 但它有一个前置条件：设备必须在线（online == true），否则直接返回 null
     *
     * 典型使用场景：
     * - 工厂测试：获取 RSSI、获取电压、获取状态
     * - 运营排障：确认设备实时状态（前提是设备在线）
     * - 页面展示：展示最新上报状态（前提在线）
     *
     * 注意：
     * - 该方法返回的是“最新缓存/最新一条数据”，不是实时下发指令去设备获取
     * - 是否“实时”，取决于 spinGet(...) 背后数据来源（Redis/内存/DB）以及设备上报频率
     *
     * @param imei     设备唯一标识（芯片 IMEI / 设备IMEI）
     * @param typeCode 设备类型编码（用于路由到不同 DTO 类型/不同数据结构）
     * @param <T>      返回的数据类型（通过 typeCode 决定，例如 HygieneInfoDTO）
     * @return 最新数据对象；若设备不在线则返回 null
     */
    public static <T> T getNewest(String imei, String typeCode) {

        /**
         * 【1】先判定设备是否在线
         *
         * DeviceCommandEngine.online(imei) 的语义（常见实现）：
         * - 第一类（更常见）：只做“通道在线判断”
         *   例如：ChannelManager.online(imei) / Redis 在线标记 / 内存映射判断
         *   这种实现【不会发 ping 指令】、不会和设备交互，只是判断 server 是否持有该 imei 的连接
         *
         * - 第二类（较少见）：在线判断里会主动 ping（发一个心跳包等待回应）
         *   如果你们 online() 内部调用了 deviceCallService.ping(...) 或写 channel 等，才算真正 ping
         *
         * ⚠所以：仅凭方法名 online() 不能断定是否发 ping，要看 online() 的源码实现。
         *
         * 这里的目的：
         * - 如果设备已经离线，那么“最新数据”可能是旧缓存/旧记录
         * - 你们选择的策略是：离线就直接不给（返回 null），强制上层走“设备离线处理”
         */
        boolean p = DeviceCommandEngine.online(imei);

        /**
         * 【2】设备不在线：直接返回 null
         *
         * 返回 null 的影响（上层调用需要注意）：
         * - 例如你之前的 getRssi()：
         *   HygieneInfoDTO newest = DeviceSpinService.getNewest(...);
         *   newest == null -> throw DeviceException(...)
         *
         * 即：离线时你们会把“获取最新状态失败”转换成设备异常，而不是返回一个默认值。
         */
        if (!p)
            return null;

        /**
         * 【3】设备在线：进入 spinGet(...) 获取最新数据
         *
         * spinGet(...) 的典型语义（根据命名推断）：
         * - “Spin” 很像“自旋获取/轮询获取”：
         *   可能会在短时间内循环查询缓存，直到满足条件（predicate 为 true）或超时
         * - 也可能是：从一个“实时缓存/环形缓冲/最新状态表”里取最新值
         *
         * 参数解释：
         * 1）imei：
         *    - 查询维度：指定哪台设备
         *
         * 2）Objects::nonNull：
         *    - 判定条件 predicate：取到的结果不为 null 就认为成功
         *    - 这意味着 spinGet 可能会重复尝试多次，直到拿到非 null 数据
         *
         * 3）ContainerTypeEnum.getClass(typeCode)：
         *    - 根据 typeCode 映射出一个 Class 类型（返回 T 的实际类型）
         *    - 例如：typeCode=HYGIENE -> HygieneInfoDTO.class
         *    - 这样 spinGet 才知道要从缓存/通道里反序列化成什么 DTO 类型
         *
         * 风险点：
         * - 如果 typeCode 映射不到 Class（返回 null），spinGet 可能抛异常或永远拿不到数据
         * - 如果设备虽然在线，但尚未上报任何状态，spinGet 可能会阻塞等待（看内部是否有超时）
         * - 如果 spinGet 内部没有超时保护，在设备在线但无数据时可能卡死线程
         */
        return spinGet(imei, Objects::nonNull, ContainerTypeEnum.getClass(typeCode));
    }


    public static <T> T spinGet(String imei, Function<T, Boolean> compile, Class<T> clazz) {
        T info;
        for (int i = 0; i < SPIN_TIMES; i++) {
            try {
                Thread.sleep(SPIN_INTERVAL);// 等待 500ms
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            info = clazz.cast(DeviceInfoCache.getInfo(imei));
            if (info == null) continue;
            Boolean rs = compile.apply(info);
            if (rs)
                return info;
        }
        return null;
    }

}

package com.yunji.cabinet.device;

import com.yunji.cabinet.dto.DeviceBindDTO;
import com.yunji.hygiene.entity.dto.DeviceInfoDTO;
import com.yunji.system.context.SystemUtil;
import org.redisson.api.RMap;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 设备信息缓存工具类（Redis / Redisson）
 *
 * 该类的核心作用：把“设备相关的临时信息/运行态信息”放到缓存里，方便多模块快速读取。
 *
 * 主要缓存两类数据：
 * 1) 设备绑定信息（DeviceBindDTO）：以二维码 qrCode 为维度，存到 Redis KV，带 TTL（50分钟）
 *    - 典型场景：工厂测试或激活流程中，“先生成二维码/扫码”，再“绑定芯片 IMEI”，中间需要暂存绑定数据
 *    - 这种数据是“短生命周期数据”，适合使用 Redis set(key,value,ttl) 形式存储
 *
 * 2) 设备运行信息（DeviceInfoDTO）：以 IMEI 为维度，存到 Redisson RMap（Redis Hash）
 *    - 典型场景：设备上线、心跳、信号强度、固件版本、设备状态等运行信息，需要被随时读写
 *    - 这种数据更像一个“全局设备状态表”，适合用 Map 结构维护（RMap -> Redis hash）
 *
 * 说明：
 * - 这是一个纯 static 工具类：没有 Spring 注入，也没有实例化（一般也不需要实例化）
 * - 强依赖 SystemUtil 提供的 redisCache() / redisson 客户端对象
 */
public class DeviceInfoCache {

    /**
     * 缓存：二维码绑定信息（qrCode -> DeviceBindDTO）
     *
     * key 规则：
     *   DeviceCacheCode.DEVICE_BIND + qrCode
     *
     * ttl：
     *   50 分钟
     *
     * 为什么要 TTL：
     * - 绑定流程通常是短时间内完成（扫码 -> 绑定 -> 入库/激活）
     * - 如果用户/工厂人员中途停了，缓存也需要自动过期，防止垃圾数据长期占用缓存
     *
     * @param deviceBind 绑定信息对象（包含 qrCode、imei、containerType 等字段）
     */
    public static void setBindMsg(DeviceBindDTO deviceBind) {
        // SystemUtil.redisCache()：项目封装的 Redis 操作工具（通常对 StringRedisTemplate/Redisson 做了适配）
        // set(key, value, ttl, unit)：写入 Redis KV，并设置过期时间
        SystemUtil.redisCache().set(
                DeviceCacheCode.DEVICE_BIND + deviceBind.getQrCode(), // 拼接缓存 key：固定前缀 + 二维码
                deviceBind,                                           // value：绑定对象
                50,                                                   // TTL：50
                TimeUnit.MINUTES                                      // 单位：分钟
        );
    }

    /**
     * 获取：二维码绑定信息
     *
     * @param qrcode 二维码内容/二维码标识
     * @return DeviceBindDTO（如果 key 不存在或已过期，返回 null）
     */
    public static DeviceBindDTO getBindMsg(String qrcode) {
        // 直接按 key 获取缓存对象
        return SystemUtil.redisCache().get(DeviceCacheCode.DEVICE_BIND + qrcode);
    }

    /**
     * 删除：二维码绑定信息
     *
     * 常见触发时机：
     * - 绑定流程完成后（已经落库/激活成功），可以立即删除缓存，避免重复使用
     * - 绑定信息校验失败时，清理掉脏数据
     *
     * @param qrcode 二维码
     * @return Boolean 删除是否成功（一般 true 表示删除成功；false 可能是 key 不存在或删除失败）
     */
    public static Boolean removeBindMsg(String qrcode) {
        // delete(key)：删除 Redis KV
        return SystemUtil.redisCache().delete(DeviceCacheCode.DEVICE_BIND + qrcode);
    }

    /**
     * 获取设备信息 Map（Redisson RMap）
     *
     * 这个 RMap 典型对应 Redis 中的 Hash 结构：
     *   key = DeviceCacheCode.DEVICE_INFO_CACHE_CODE
     *   field = imei
     *   value = DeviceInfoDTO（序列化后存入 Redis）
     *
     * 为什么用 RMap：
     * - 更符合“全局设备运行态数据表”的语义：按 IMEI 快速读写
     * - 多个字段存在同一个 hash key 下，便于管理
     * - 相比为每台设备单独建一个 Redis key（KV），hash 在某些场景下更集中、更好维护
     *
     * @return RMap<String, DeviceInfoDTO>
     */
    public static RMap<String, DeviceInfoDTO> map() {
        // SystemUtil.redisson：Redisson 客户端（Redis 分布式对象）
        // getMap(...)：获取指定名称的分布式 Map（底层是 Redis hash）
        return SystemUtil.redisson.getMap(DeviceCacheCode.DEVICE_INFO_CACHE_CODE);
    }

    /**
     * 写入设备运行信息（以 IMEI 为 key）
     *
     * 典型场景：
     * - 设备首次连接上线，创建/刷新 DeviceInfoDTO
     * - 设备心跳上报时，更新电量、信号、时间戳等信息
     *
     * @param info 设备信息对象（必须包含 imei）
     */
    public static void createInfo(DeviceInfoDTO info) {
        // put(imei, info)：写入/覆盖
        // 注意：如果 imei 已存在，会覆盖旧值（一般符合“状态刷新”语义）
        map().put(info.getImei(), info);
    }

    /**
     * 删除设备运行信息
     *
     * 典型场景：
     * - 设备解绑/删除设备
     * - 设备下线后需要清理运行态信息（是否清理看业务：有些业务会保留最后一次状态）
     *
     * @param imei 设备唯一标识
     */
    public static void removeInfo(String imei) {
        map().remove(imei);
    }

    /**
     * 获取设备运行信息（原始类型：DeviceInfoDTO）
     *
     * @param imei 设备唯一标识
     * @return DeviceInfoDTO（不存在返回 null）
     */
    public static DeviceInfoDTO getInfo(String imei) {
        return map().get(imei);
    }

    /**
     * 获取设备运行信息（支持强转为指定类型）
     *
     * 为什么需要这个方法：
     * - 有些系统会让不同类型设备的 info DTO 继承同一个基类（或实现同接口）
     * - map() 里声明的是 DeviceInfoDTO，但实际 value 可能是它的子类对象
     * - 调用方希望直接拿到子类类型，避免手写强转
     *
     * 注意：
     * - clazz.cast(...) 如果类型不匹配，会抛 ClassCastException
     *
     * @param imei  设备唯一标识
     * @param clazz 目标类型（例如：SomeDeviceInfoDTO.class）
     * @return 转换后的对象（不存在返回 null；类型不匹配会抛异常）
     */
    public static <T> T getInfo(String imei, Class<T> clazz) {
        // clazz.cast(...)：Java 标准的安全强转写法（本质仍是运行时检查）
        return clazz.cast(map().get(imei));
    }

    /**
     * 按设备类型 typeCode 获取设备信息（自动映射到具体 DTO Class）
     *
     * 关键点：
     * - ContainerTypeEnum.getClass(typeCode) 用于把 typeCode 映射成一个 DTO 类型 Class
     *   例如：
     *     "HYGIENE" -> HygieneDeviceInfoDTO.class
     *     "WIPE"    -> WipeDeviceInfoDTO.class
     *
     * - Objects.requireNonNull(...)：
     *   如果 typeCode 找不到对应 class，立刻抛 NullPointerException（带有明确的失败点）
     *   这样可以尽早暴露“typeCode 配置缺失/传参错误”，而不是在后面 cast 时产生更难排查的问题
     *
     * 注意风险：
     * - 如果 map 里存的对象实际类型与 getClass(typeCode) 不一致，会触发 ClassCastException
     * - 所以需要保证：写入 map().put(imei, info) 时，info 的真实类型与 typeCode 一致
     *
     * @param imei     设备唯一标识
     * @param typeCode 设备类型编码
     * @return 对应类型的设备信息对象
     */
    public static <T> T getInfoByType(String imei, String typeCode) {
        // 1) 根据 typeCode 获取对应的 DTO Class（如果不存在，直接抛 NPE）
        // 2) 再按 imei 从 map 里取出对象，并 cast 成对应类型
        return getInfo(imei, Objects.requireNonNull(ContainerTypeEnum.getClass(typeCode)));
    }
}

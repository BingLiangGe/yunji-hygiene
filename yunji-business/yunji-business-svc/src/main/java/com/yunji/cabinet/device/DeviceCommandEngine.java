package com.yunji.cabinet.device;

import cn.hutool.core.util.BooleanUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSONObject;
import com.yunji.cabinet.bo.CommonDeviceInfoBO;
import com.yunji.cabinet.domain.DeviceEventDO;
import com.yunji.cabinet.dto.device.DeviceCommandDTO;
import com.yunji.cabinet.dto.device.DeviceEventDTO;
import com.yunji.cabinet.dto.device.UpgradeCommandDTO;
import com.yunji.cabinet.service.impl.DeviceService;
import com.yunji.common.base.response.Response;
import com.yunji.common.cache.LockUtil;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.exception.device.DeviceErrorEnum;
import com.yunji.common.exception.device.DeviceException;
import com.yunji.common.utils.JsonUtil;
import com.yunji.common.utils.spring.SpringUtils;
import com.yunji.hygiene.entity.dto.DeviceInfoDTO;
import com.yunji.order.domain.OrderDetailDO;
import com.yunji.order.dto.OrderOrdinalDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 设备命令引擎（抽象基类）
 *
 * ✅ 作用定位（非常重要）：
 * 1）对外提供“统一的设备能力接口”（RSSI、在线状态、门/锁状态、红外测试、库存数量、出货测试等）
 * 2）对内封装“设备侧 HTTP/签名调用”与“并发控制（分布式锁）”
 * 3）对不同设备类型（湿纸巾柜 / 其他柜型）提供“策略扩展点”（通过子类实现抽象方法）
 *
 * ✅ 典型调用链（你们系统里常见）：
 * - Controller/Business（下单/支付/出货） -> DeviceStrategyFactory.getStrategy(type) -> strategy.xxx(...)
 * - 或直接调用本类静态方法：DeviceCommandEngine.executeCommand / validateOnline / online 等
 *
 * ⚠️ 设计特性：
 * - 这里同时包含：抽象实例方法（用于多策略）+ 静态工具方法（全局调用）
 * - 静态字段 DEVICE_URI 通过 Spring @Value 注入（注意其风险：见 setCommandUrl 注释）
 *
 * @author
 * @date 2025/1/14 17:13
 */
public abstract class DeviceCommandEngine {

    private static final Logger log = LoggerFactory.getLogger(DeviceCommandEngine.class);

    /**
     * 设备服务网关/设备中台的基础 URL（例如：http://xxx:62521/device/hygiene）
     *
     * ⚠️ 注意：这里是 static 字段，但是通过 Spring 的 @Value 注入。
     *   - Spring 注入发生在 Bean 初始化阶段，注入的是 setCommandUrl(String)
     *   - 如果项目中存在多环境/多配置刷新，需要确保 DEVICE_URI 始终是正确值
     *   - 如果出现 DEVICE_URI 为空：调用 HttpUtil.get / post 会直接 NPE 或请求错误
     *
     * ✅ 建议（不改代码也要清楚风险）：
     *   - 确保 device.url 在所有环境都配置
     *   - 或在使用 DEVICE_URI 前做非空断言（当前代码未做）
     */
    private static String DEVICE_URI;

    /**
     * Spring 配置注入设备服务 URL
     * - @Value("${device.url:''}") 表示：如果 device.url 未配置，默认空字符串
     *
     * ⚠️ 风险：默认 '' 会导致 DEVICE_URI = ""，后续拼接成 "/command" 这种相对路径，
     *    可能直接请求当前应用域名（错误）或抛异常，排查会很痛苦。
     */
    @Value("${device.url:''}")
    public void setCommandUrl(String deviceUri) {
        DEVICE_URI = deviceUri;
    }

    // =========================
    // 抽象方法：由不同设备类型的策略子类实现
    // =========================

    /**
     * 获取设备类型编码（例如 Hygiene/Wipe/...）
     * 通常用于策略工厂匹配、缓存区分、设备事件记录等。
     */
    public abstract String getTypeCode();

    /**
     * 获取设备信号强度 RSSI（一般用于工厂测试 / 设备诊断）
     * @param imei 设备芯片 IMEI
     */
    public abstract Integer getRssi(String imei);

    /**
     * 顶部红外测试（具体含义以硬件协议为准）
     * 通常用于测试红外是否遮挡/是否工作正常
     */
    public abstract List<Integer> topInfraredTest(String imei);

    /**
     * 根据设备事件（上报/响应）解析并构建设备信息（子类可解析不同结构）
     */
    public abstract CommonDeviceInfoBO getDeviceInfo(DeviceEventDO data);

    /**
     * 获取当前设备各商品/货道数量（用于库存/盘点/同步）
     * @return List<OrderOrdinalDTO>（你们系统里可能代表：货道号、商品序号、数量等）
     */
    public abstract List<OrderOrdinalDTO> getProductNums(String imei);

    /**
     * 出货开关检测（通常用于工厂测试：检查出货门/开关是否正常）
     * @return true/false 表示检测结果
     */
    public abstract Boolean shippingTest(String imei);

    /**
     * 查询设备是否锁住（可能是门锁状态/安全锁状态，具体看硬件定义）
     */
    public abstract boolean isLock(String imei);

    /**
     * 获取某种设备类型下某商品的“库存上限/货道容量上限”
     */
    public abstract Integer getProductCeiling(String typeCode, Long productId);

    /**
     * 支付前校验（非常关键）
     * - 目的：用户付钱前必须确保设备能够出货，否则造成“已支付但无法出货”事故
     * - 典型校验：货道状态、库存、门状态、卡纸/卡货、出货仓状态、设备自检状态等
     *
     * @param imei 设备 IMEI
     * @param orderDetails 订单明细（用于校验具体购买的商品是否可出）
     */
    public abstract void orderPayValidate(String imei, List<OrderDetailDO> orderDetails);

    // =========================
    // 通用静态方法：跨策略通用的能力/工具方法
    // =========================

    /**
     * 通用设备信息构建（从设备事件 before/after 命令中解析）
     *
     * @param data 设备事件记录（包含 beforeCmd / afterCmd）
     * @param valueType 设备类型/结构类型（用于选择反序列化 Class）
     * @return CommonDeviceInfoBO(before, after)
     */
    public static CommonDeviceInfoBO getDeviceInfo(DeviceEventDO data, String valueType) {
        // ContainerTypeEnum.getClass(valueType)：根据类型拿到对应 DTO/VO Class
        // JsonUtil.readValue：反序列化 JSON 为对象
        return new CommonDeviceInfoBO(
                JsonUtil.readValue(data.getBeforeCmd(), ContainerTypeEnum.getClass(valueType)),
                JsonUtil.readValue(data.getAfterCmd(), ContainerTypeEnum.getClass(valueType))
        );
    }

    /**
     * 下发设备指令（核心方法之一）
     *
     *  核心语义：
     * - 对同一个 imei 做“互斥执行”：同一时刻只能有一个指令在飞
     * - 请求设备服务：POST {DEVICE_URI}/command
     * - 依赖 DeviceSignatureUtil：通常是带签名/鉴权/加密的 HTTP 调用封装
     *
     * 并发控制：
     * - LockUtil.tryLock(commandDTO.getImei(), 0, 60)
     *   wait=0 秒：立即尝试，不等待
     *   lease=60 秒：60 秒后自动过期，避免死锁
     *
     *  注意：
     * - finally 里无条件 unlock，即使没加到锁也会 unlock（取决于 LockUtil 实现是否安全）
     * - “锁 key = imei” 代表：同设备互斥，不同设备互不影响
     */
    public static boolean executeCommand(DeviceCommandDTO commandDTO) {
        // 以 imei 为粒度加锁，保证同一设备同一时刻只有一个指令执行
        boolean lock = LockUtil.tryLock(commandDTO.getImei(), 0, 60);

        try {
            if (lock) {
                // 1) 清理设备缓存：让后续查询拿到最新状态（避免使用旧缓存）
                //    这里 removeInfo 的含义：通常是“指令执行前先清掉缓存”，等待设备回传后再写入新状态
                DeviceInfoCache.removeInfo(commandDTO.getImei());

                // 2) 将指令对象序列化为 JSON
                String jsonString = JsonUtil.toJsonString(commandDTO);

                // 3) 调用设备服务（带签名）
                //    真实接口：{device.url}/command
                String result = DeviceSignatureUtil.post(DEVICE_URI + "/command", jsonString);

                // 4) 将设备服务返回 JSON 转为你们统一 Response 对象
                //    注意：这里使用了 fastjson2 的 parseObject，且 Response 是 raw 类型
                Response<?> response = JSONObject.parseObject(result, Response.class);

                // 5) 判断是否 ACK 成功（response.isSuccess()）
                boolean ack = response.isSuccess();

                // 6) 失败打印日志（包含 msg 与指令内容，便于排查）
                if (!ack) {
                    log.error("response.getMsg:{},cmd:{}", response.getMsg(), JsonUtil.toJsonString(commandDTO));
                }
                return ack;
            } else {
                // 没拿到锁：说明同一 imei 正在执行其他指令（并发冲突）
                // 这里抛业务异常给上层：提示“指令正在执行中”
                // 你这里的异常字符串用了 "{imei}" 占位，是否能格式化取决于 ServiceException 实现
                throw new ServiceException("柜子:{imei}你的指令正在执行中", commandDTO.getImei());
            }
        } finally {
            // 无论成功失败，都要释放锁，避免后续该设备永远无法执行指令
            LockUtil.unlock(commandDTO.getImei());
        }
    }

    /**
     * 新增设备事件记录（落库）
     *
     * ✅ 作用：
     * - 每次执行设备事件（executeEvent）之前，先在数据库里记录事件（用于追踪、对账、审计）
     * - 会尝试从缓存读取“执行前状态 beforeCmd”，方便后续对比 before/after
     *
     * @return eventId（如果异常则返回 0）
     */
    public static int addEvent(DeviceEventDTO eventDTO) {
        int eventId = 0;
        try {
            // 从 Spring 容器中获取 DeviceService（静态上下文取 Bean 的写法）
            DeviceService deviceService = SpringUtils.getBean(DeviceService.class);

            // 初始化 DeviceEventDO（把 DTO 转成 DO，包含 imei/type/事件/指令等）
            DeviceEventDO deviceEventDO = DeviceConvert.initDeviceEvent(eventDTO);

            // 从缓存里获取“执行前状态”信息
            // - getInfoByType：按 imei + containerType 找对应的缓存对象
            Object info = DeviceInfoCache.getInfoByType(
                    eventDTO.getCommandDTO().getImei(),
                    deviceEventDO.getContainerType()
            );

            // 如果缓存存在，就写入 beforeCmd（用于前后差异对比）
            if (info != null) {
                deviceEventDO.setBeforeCmd(JsonUtil.toJsonString(info));
            }

            // 创建事件记录（落库）
            deviceService.createEvent(deviceEventDO);

            // 返回 eventId
            eventId = deviceEventDO.getEventId().intValue();
        } catch (Exception e) {
            // 不影响主流程：这里异常只记录日志，eventId 返回 0
            log.error("DeviceCommandEngine executeEvent errorData:{}", JsonUtil.toJsonString(eventDTO), e);
        }
        return eventId;
    }

    /**
     * 执行设备事件（带事件记录）
     *
     *  处理流程：
     * 1）先 addEvent 生成 eventId 并写到 commandDTO 里
     * 2）再 executeCommand 下发指令
     */
    public static boolean executeEvent(DeviceEventDTO eventDTO) {
        DeviceCommandDTO commandDTO = eventDTO.getCommandDTO();

        // 先落事件，获得 eventId（用于后续设备回传关联）
        commandDTO.setEventId(addEvent(eventDTO));

        // 下发指令
        return executeCommand(commandDTO);
    }

    /**
     * 查询设备是否在线（调用设备服务 /status/{imei}）
     *
     *  同样加锁原因：
     * - 避免与 executeCommand 同时对同一设备执行多次远程请求（也可能是你们的约束：同 imei 互斥）
     *
     * @return true 在线 / false 离线 或未拿到锁
     */
    public static boolean online(String imei) {
        // wait=30：最多等 30 秒拿锁
        // lease=60：锁 60 秒自动过期
        boolean lock = LockUtil.tryLock(imei, 30, 60);
        try {
            if (lock) {
                // HttpUtil.get 返回字符串 "true"/"false" 或 "1"/"0" 等
                // BooleanUtil.toBoolean 会做兼容解析
                return BooleanUtil.toBoolean(HttpUtil.get(DEVICE_URI + "/status/" + imei));
            }
        } finally {
            LockUtil.unlock(imei);
        }
        // 没拿到锁或异常：默认认为离线（这里属于保守策略）
        return false;
    }

    /**
     * 电池校验的别名方法（语义更明确：验证电池）
     * 实际调用：isVolt(imei)
     */
    public static void validateBattery(String imei) {
        isVolt(imei);
    }

    /**
     * 校验设备在线（用于下单/支付/出货前的硬校验）
     *
     * 1）imei 非空校验
     * 2）online(imei) 调设备服务确认在线
     * 3）离线则抛 DeviceException（携带错误码 DeviceErrorEnum.CHECKED_202504）
     */
    public static void validateOnline(String imei) {
        // imei 为空直接抛业务异常（避免请求 /status/null）
        ServiceException.throwException(!StringUtils.hasLength(imei), "imei为空");

        // 不在线则抛设备异常（上层捕获后可提示用户换设备购买）
        if (!online(imei)) {
            throw new DeviceException(DeviceErrorEnum.CHECKED_202504, imei);
        }
    }

    /**
     * 校验设备是否处于休眠状态
     *
     * ✅ 场景：
     * - 设备休眠时可能无法立即响应指令（例如电机、门控、红外等）
     * - 所以支付前/出货前如果检测到休眠，直接阻断交易
     *
     * 数据来源：
     * - DeviceInfoCache.getInfo(imei)：缓存中的设备信息（由设备上报/轮询得到）
     */
    public static void validateSleep(String imei) {
        DeviceInfoDTO info = DeviceInfoCache.getInfo(imei);

        // sleepStatus == 1 表示休眠（具体枚举以设备端约定为准）
        if (info != null && info.getSleepStatus() == 1) {
            log.error("设备{}正在休眠中，无法执行指令", imei);

            // 注意：这里抛 ServiceException 给用户提示，不暴露设备内部细节
            throw new ServiceException("当前设备异常！请使用其他设备购买，谢谢！");
        }
    }

    /**
     * 是否正在升级中（调用设备服务 /upgrading/{imei}）
     *
     * ✅ 用途：
     * - 升级期间设备可能无法稳定执行出货/门控等指令
     * - 在 upgrade(...) 前会用它做校验，避免重复升级
     */
    public static boolean isUpGrading(String imei) {
        return BooleanUtil.toBoolean(HttpUtil.get(DEVICE_URI + "/upgrading/" + imei));
    }

    /**
     * 电压/电量是否足够（低电量禁止交易/执行指令）
     *
     * 数据来源：DeviceInfoCache.getInfo(imei) 中的 battleLevel（电量百分比）
     *
     * 注意：
     * - 当前策略：<=20 直接阻断（阈值可配置会更灵活）
     * - 如果缓存 info 为空：这里不会拦截（可能导致低电量未被识别）
     */
    public static void isVolt(String imei) {
        DeviceInfoDTO info = DeviceInfoCache.getInfo(imei);

        // battleLevel <= 20：电量过低
        if (info != null && info.getBattleLevel() <= 20) {
            log.error("设备{}电池电量不足，无法执行指令", imei);
            throw new ServiceException("当前设备电量过低！请使用其他设备购买，谢谢！");
        }
    }

    /**
     * 设备升级入口（调用设备服务 /upgrade）
     *
     * ✅ 流程：
     * 1）先校验不在升级中（避免重复升级）
     * 2）补齐 UpgradeCommandDTO 的 event/cmd 等字段
     * 3）POST 到设备服务 /upgrade
     * 4）解析 Response，返回 success
     *
     * ⚠️ 注意：
     * - Assert.isTrue(!isUpGrading(...), "正在升级中")
     *   如果正在升级，会抛 IllegalArgumentException（运行时异常）
     *   上层若统一捕获可能会变成系统异常提示
     */
    public static boolean upgrade(UpgradeCommandDTO upgrade) {
        // 正在升级中直接阻断
        Assert.isTrue(!isUpGrading(upgrade.getImei()), "正在升级中");

        // 升级事件一般不需要 eventId（这里设置 -1 代表“非数据库事件”或“特殊事件”）
        upgrade.setEventId(-1);

        // 事件类型：DEVICE_GRADE（枚举名）
        upgrade.setEvent(DeviceEventEnum.DEVICE_GRADE.name());

        // 指令类型：DEVICE_GRADE（枚举名）
        upgrade.setCmd(DeviceCommandEnum.DEVICE_GRADE.name());

        // 请求序列化
        String req = JsonUtil.toJsonString(upgrade);

        // 发送升级请求（签名调用）
        String result = DeviceSignatureUtil.post(DEVICE_URI + "/upgrade", req);

        // 解析响应
        Response<?> response = JSONObject.parseObject(result, Response.class);

        return response.isSuccess();
    }

    /**
     * 获取所有柜子在线状态列表（设备服务 /statusList）
     * 返回 Object：说明上层可能直接透传给前端（不建议，但你们系统可能这么做）
     */
    public static Object cabinetStatusList() {
        return DeviceSignatureUtil.get(DEVICE_URI + "/statusList");
    }

    /**
     * 设备重置（调用设备服务 /reset/{imei}）
     *
     * ✅ 用途：
     * - 工厂测试
     * - 设备异常恢复
     *
     * ⚠️ 风险：
     * - 重置可能导致设备短时间离线/状态清空
     * - 建议限制权限或只对测试环境开放
     */
    public static boolean reset(String imei) {
        return BooleanUtil.toBoolean(HttpUtil.get(DEVICE_URI + "/reset/" + imei));
    }

    // ==========================================
    // 下面 main 方法被注释：用于手动循环 ping/status 测试
    // 典型用途：工厂现场/现场排查设备在线状态
    // ==========================================
//    static int c = 0;
//    public static void main(String[] args) {
//        String imei = "860137073899816";
//        String url = "http://117.21.14.222:62521/device/hygiene" + "/status/" + imei;
//        while (true) {
//            try {
//                LocalDateTime start = LocalDateTime.now();
//                System.out.println(start + " 开始执行ping 唤醒 imei:" + imei + " , 第" + ++c + "次");
//                String s = HttpUtil.get(url);
//                LocalDateTime end = LocalDateTime.now();
//                System.out.println(end + " 执行结果：" + s);
//                Thread.sleep(5 * 60 * 1000L);
//            } catch (Exception e) {
//                System.out.println("error :" + e.getMessage());
//                e.printStackTrace();
//            }
//        }
//    }
}

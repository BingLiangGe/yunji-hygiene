package com.yunji.web.app.cabinet;

import com.google.common.collect.Lists;
import com.yunji.cabinet.business.DeviceBusiness;
import com.yunji.cabinet.cache.CabinetCache;
import com.yunji.cabinet.context.validate.CabinetValidate;
import com.yunji.cabinet.device.*;
import com.yunji.cabinet.device.factory.DeviceStrategyFactory;
import com.yunji.cabinet.domain.ContainerDO;
import com.yunji.cabinet.dto.CabinetActivateDTO;
import com.yunji.cabinet.dto.DeviceBindDTO;
import com.yunji.cabinet.dto.device.DeviceCommandDTO;
import com.yunji.cabinet.dto.device.DeviceShoppingDTO;
import com.yunji.cabinet.params.DeviceEventParam;
import com.yunji.cabinet.service.impl.ContainerService;
import com.yunji.cabinet.service.impl.DeviceService;
import com.yunji.cabinet.vo.CodeUrlVO;
import com.yunji.cabinet.vo.DeviceEventVO;
import com.yunji.common.annotation.RepeatSubmit;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.exception.device.DeviceErrorEnum;
import com.yunji.common.exception.device.DeviceException;
import com.yunji.common.utils.ExcelUtil;
import com.yunji.common.utils.ImeiUtil;
import com.yunji.common.utils.StringUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Objects;

/**
 * @author : peter-zhu
 * @date : 2025/1/25 10:19
 * @description : TODO
 */
@RestController
@Api(tags = "设备工厂测试")
@RequestMapping("/gateway/device")
@Slf4j
public class AppDeviceController {
    private static final String SHEET_NAME = "二维码地址";

    @Resource
    private DeviceBusiness deviceBusiness;

    @Resource
    private ContainerService cabinetService;

    @Resource
    private DeviceService deviceService;

    @GetMapping("/randomUrl")
    @ApiOperation("导出随机生成二维码链接")
    public void generateQRCode(@RequestParam("number") int nums, HttpServletResponse response) {
        List<CodeUrlVO> codeUrlVOS = deviceBusiness.generateQRCode(nums);

        // —— 只打印这一行的结果（数量 + 全量URL）——
        log.info("Generated {} QR URLs: {}",
                codeUrlVOS.size(),
                codeUrlVOS.stream().map(CodeUrlVO::getCodeUrl).collect(java.util.stream.Collectors.toList()));

        ExcelUtil<CodeUrlVO> util = new ExcelUtil<>(CodeUrlVO.class);
        util.exportExcel(response, codeUrlVOS, SHEET_NAME);
    }

    @RepeatSubmit
    @ApiOperation("根据二维码拿货柜信息(仅工厂测试调用)")
    @GetMapping("/getFacContainer/{qrCode}")
    public Response<?> getFacContainer(@PathVariable("qrCode") String qrCode) {
        //DeviceValidate.isPermission();
        return ResponseHelper.success(cabinetService.getByQrcode(qrCode));
    }

    @RepeatSubmit
    @PostMapping("/bindCode")
    @ApiOperation("绑定二维码和芯片信息(仅工厂测试调用)")
    public Response<?> bindQRCodeChip(@RequestBody @Valid DeviceBindDTO dto) {
//        boolean b = LockUtil.lockWithoutThread(CABINET_BIND_LOCK + dto.getImei(), 3, 50, TimeUnit.SECONDS);
//        if (b)
        DeviceValidate.isPermission();
        ImeiUtil.validateImei(dto.getImei());
        deviceBusiness.bindQRCodeChip(dto);
//        else
//            throw new ServiceException("此imei正在操作中：" + dto.getImei());
        return ResponseHelper.success("绑定成功");
    }

    /**
     * 工厂测试接口：激活并创建货柜
     *
     * 核心目的（从“产线流程”角度看）：
     * 1）先通过二维码 qrCode 取出“已绑定的 imei/sn”等信息（绑定接口 bindCode 先做）
     * 2）校验绑定信息存在（没绑定就不能创建）
     * 3）补充本次创建的柜子类型 typeCode/containerType
     * 4）调用业务层 createCabinet 落库创建货柜（通常会写：货柜表、设备表、关系表等）
     * 5）创建完成后做一次“在线探活 + 唤醒”（让设备尽快在线，便于后续工厂测试/出货测试）
     *
     * 注意：
     * - 这是“仅工厂测试调用”的接口，往往并发不高，但非常依赖缓存绑定信息
     * - 该方法里出现了 Thread.sleep，会阻塞 HTTP 线程；工厂测试可接受，线上不建议
     */
    @RepeatSubmit
    @ApiOperation("激活并创建货柜(仅工厂测试调用)")
    @PostMapping("/createCabinet")
    public Response<?> createCabinet(@RequestBody CabinetActivateDTO dto) {

        // =========================================================
        // Step 1：权限校验（工厂测试接口必须做权限控制）
        // ---------------------------------------------------------
        // 防止外部人员/线上环境误调用导致：
        // - 乱绑定/乱创建货柜
        // - 数据污染（设备归属错乱）
        // - 安全风险（设备被非授权激活）
        // =========================================================
        DeviceValidate.isPermission();

        // =========================================================
        // Step 2：从缓存读取“二维码绑定信息”
        // ---------------------------------------------------------
        // getBindMsg(qrCode) 典型语义：
        // - 从 Redis / 本地缓存读取：qrCode -> DeviceBindDTO(imei/sn/其它字段)
        //
        // 该绑定信息通常来自前一步接口：
        // - /bindCode 绑定二维码和芯片信息
        //
        // 风险点：
        // - 如果绑定信息设置了 TTL，过期后这里会拿到 null
        // - 如果产线操作顺序错了（没先 bindCode），这里也会 null
        // =========================================================
        DeviceBindDTO bindMsg = DeviceInfoCache.getBindMsg(dto.getQrCode());

        // =========================================================
        // Step 3：校验绑定信息不为空（否则直接阻断）
        // ---------------------------------------------------------
        // bindNonNull(bindMsg) 典型行为：
        // - bindMsg == null 直接抛异常（ServiceException/DeviceException）
        // - 提示“二维码未绑定 imei”“请先绑定”等
        //
        // 目的：
        // - 避免后续 bindMsg.getImei() 直接 NPE
        // - 避免创建出“没有设备 imei”的脏货柜
        // =========================================================
        DeviceValidate.bindNonNull(bindMsg);

        // =========================================================
        // Step 4：取出 IMEI（设备唯一标识）
        // ---------------------------------------------------------
        // 后续用于：
        // - 设备在线探活（DeviceCommandEngine.online）
        // - 唤醒设备（deviceService.onlineAndWakeup）
        // =========================================================
        String imei = bindMsg.getImei();

        // =========================================================
        // Step 5：把本次要创建的柜子类型写回 bindMsg
        // ---------------------------------------------------------
        // CabinetActivateDTO.dto.getTypeCode()：前端选择的类型（湿纸巾柜/湿厕纸机/其它）
        // bindMsg.setContainerType(...)：让业务层 createCabinet 知道要创建什么类型的柜子
        //
        // 这里相当于把两个来源的数据合并：
        // - qrCode -> 绑定信息（imei/sn）
        // - createCabinet 入参 -> typeCode（柜子类型）
        // =========================================================
        bindMsg.setContainerType(dto.getTypeCode());

        // =========================================================
        // Step 6：调用业务层创建货柜（核心落库动作）
        // ---------------------------------------------------------
        // deviceBusiness.createCabinet(bindMsg) 典型会做：
        // - 校验 imei 是否已存在/是否已绑定过其它柜子
        // - 校验 qrCode 是否已经创建过柜子
        // - 写入货柜信息表（ContainerDO）
        // - 写入设备信息表（DeviceDO / HygieneDeviceDO）
        // - 写入二维码与货柜/设备的关联关系
        // - 初始化货道/格子数据（可选）
        //
        // 返回 b：
        // - true：创建成功
        // - false：创建失败（或被拦截）
        // =========================================================
        boolean b = deviceBusiness.createCabinet(bindMsg);

        // =========================================================
        // Step 7：创建后尝试做一次“在线探活 + 唤醒”
        // ---------------------------------------------------------
        // 目的：
        // - 工厂测试阶段，希望创建完柜子后设备马上在线、能马上下发命令
        // - 避免下一步测试（开门/出货/读状态）因为设备休眠/离线失败
        //
        // 注意：
        // - 这里 try/catch 包住：即使 ping/唤醒失败，也不影响“货柜创建结果 b”
        //   （你们选择的是：创建成功更重要，唤醒失败只打日志）
        // =========================================================
        try {

            // ---------------------------------------------------------
            // 7.1 在线检测（可能走 /status/{imei} 强探活 -> ping）
            // ---------------------------------------------------------
            // DeviceCommandEngine.online(imei)：
            // - 从你之前贴的实现看，它会对 imei 加锁，然后 HttpUtil.get 调 /status/{imei}
            // - /status/{imei} 内部会调用 deviceCallService.ping(imei, true)
            // - 所以这里“有可能是真 ping”（取决于 /status 实现是否 ping）
            //
            // 返回值你这里没接，说明你只是“触发探活”和“探测一次”
            // ---------------------------------------------------------
            DeviceCommandEngine.online(imei);

            // ---------------------------------------------------------
            // 7.2 休眠等待 2 秒
            // ---------------------------------------------------------
            // 可能原因：
            // - 给设备一点时间处理 ping / 上报状态 / 建立稳定连接
            // - 或者给后续 wakeup 的时序留出间隔
            //
            // 风险：
            // - 阻塞 HTTP 线程 2 秒
            // - 如果并发高，会降低吞吐；工厂测试通常并发低所以可接受
            // ---------------------------------------------------------
            Thread.sleep(2000);

            // ---------------------------------------------------------
            // 7.3 在线并唤醒
            // ---------------------------------------------------------
            // deviceService.onlineAndWakeup(imei, true) 典型语义（按命名推断）：
            // - 如果设备在线：发送唤醒/激活指令，让设备进入可交互状态
            // - 第二个参数 true 可能表示：
            //   - 是否强制唤醒
            //   - 是否同时上报状态/刷新缓存
            //   - 是否记录在线状态
            //
            // 这一步通常是真正“让设备从休眠转为可用”的动作
            // ---------------------------------------------------------
            deviceService.onlineAndWakeup(imei, true);

        } catch (Exception e) {

            // ---------------------------------------------------------
            // 7.4 异常处理：只记录错误，不影响创建结果 b 的返回
            // ---------------------------------------------------------
            // 这里日志写的是 “ping失败”，但实际可能失败点有：
            // - online 调用 /status 超时
            // - ping 下发失败（无 channel / 写失败）
            // - sleep 被中断
            // - onlineAndWakeup 内部异常
            //
            // 建议（不改逻辑，仅说明）：
            // - 日志最好加上 imei 与异常堆栈，定位会更快
            // ---------------------------------------------------------
            log.error("createCabinet ping失败 qrcode{}", dto.getQrCode());
        }

        // =========================================================
        // Step 8：返回结果
        // ---------------------------------------------------------
        // ResponseHelper.handle(b, "智能柜添加失败")：
        // - b==true：返回 success
        // - b==false：返回失败 + msg="智能柜添加失败"
        //
        // 注意：
        // - 这里的返回只反映“createCabinet 落库是否成功”
        // - 不反映“设备探活/唤醒是否成功”（因为异常被 catch 吃掉了）
        // =========================================================
        return ResponseHelper.handle(b, "智能柜添加失败");
    }


    /**
     * 工厂测试：获取设备信号强度（RSSI）
     *
     * 说明：
     * 1) 仅工厂测试环境使用：用于现场测试设备通信与网络质量（2G/4G 信号强弱）
     * 2) 入参：
     *    - imei：设备唯一标识（芯片 IMEI / 设备号）
     *    - typeCode：设备类型编码（用于选择不同设备实现/协议策略）
     * 3) 返回：
     *    - Response<Integer>：业务统一返回体，data 为 rssi 数值
     * 4) 注意：
     *    - 方法会 Thread.sleep(5000) 模拟等待（真实场景可能是等待设备回包/网络延迟）
     *    - 该 sleep 会阻塞 Tomcat/Netty?（这里在 HTTP Controller 线程上阻塞），并发高会拖垮线程池
     *    - RepeatSubmit 用于防止用户频繁点击导致重复请求
     */
    @RepeatSubmit(message = "获取信号点那么快干啥")
    @ApiOperation("获取信号(仅工厂测试调用)")
    @GetMapping("/getRssi")
    public Response<Integer> getRssi(
            @RequestParam("imei") String imei,
            @RequestParam("typeCode") String typeCode
    ) throws InterruptedException {

        // =========================================================
        // Step 1：设备权限校验（工厂测试接口通常不允许线上/非授权访问）
        // ---------------------------------------------------------
        // DeviceValidate.isPermission() 典型实现（按你们系统习惯推断）：
        // - 校验当前请求是否来自“工厂测试白名单 IP / 内网”
        // - 或校验请求头 token 中的用户是否具备工厂测试权限
        // - 或校验 imei 是否在授权测试列表中
        // 校验失败通常会抛异常（ServiceException/DeviceException），由全局异常处理返回错误响应
        // =========================================================
        DeviceValidate.isPermission();

        // =========================================================
        // Step 2：根据 typeCode 选择对应设备策略/实现（策略工厂）
        // ---------------------------------------------------------
        // 你们的设备类型可能有：HYGIENE / WIPE / CHARGE / ... 等
        // 不同 typeCode 的设备协议不同，获取 RSSI 的命令/解析方式也可能不同。
        //
        // DeviceStrategyFactory.getStrategy(typeCode)：
        // - 从 Spring 容器或策略 Map 中拿到对应的设备策略实现（例如 HygieneDeviceFacService）
        // - 若 typeCode 无法匹配，通常会返回 null 或抛异常（建议你们在工厂中 assert）
        // =========================================================
        // getRssi(imei)：
        // - 由具体策略实现完成
        // - 典型链路（按你们体系）：
        //     1) 调用 DeviceCommandEngine / DeviceCallService 发送 PING/RSSI 指令
        //     2) 通过 ChannelManager 找到对应 Netty Channel
        //     3) writeAndFlush 下发数据包
        //     4) 等待设备回包
        //     5) 解析回包中的 RSSI 数值并返回
        //
        // 返回值 rssi：
        // - 一般为负数（例如 -60/-75/-90），绝对值越小信号越强
        // - 也可能是 0/99/255 这种“无效值/未知值”，取决于硬件模块协议
        // =========================================================
        Integer rssi = DeviceStrategyFactory.getStrategy(typeCode).getRssi(imei);

        // =========================================================
        // Step 3：模拟等待（或给设备回包留时间）
        // ---------------------------------------------------------
        // 这里的 Thread.sleep(5000) 会阻塞当前 HTTP 处理线程 5 秒：
        // - 如果这是生产接口，会严重影响吞吐量（线程被占用）
        // - 工厂测试接口一般并发不高，所以你们才敢这么写
        //
        // 更合理方式（建议但不强制）：
        // - 设备命令下发后使用异步回调/CompletableFuture 等待回包
        // - 或者 getRssi 内部实现就阻塞等待回包，这里不再 sleep
        // =========================================================
        Thread.sleep(5000);

        // =========================================================
        // Step 4：返回统一响应体
        // ---------------------------------------------------------
        // ResponseHelper.success(rssi)：
        // - code: 200/0
        // - msg : success
        // - data: rssi
        // =========================================================
        return ResponseHelper.success(rssi);
    }


//    @ApiOperation("顶部红外检测")
//    @GetMapping("/topInfraredTest")
//    public Response<List<Integer>> topInfraredTest(@RequestParam("imei") String imei, @RequestParam("typeCode") String typeCode) {
//        DeviceCommandEngine strategy = DeviceStrategyFactory.getStrategy(typeCode);
//        return ResponseHelper.success(strategy.topInfraredTest(imei));
//    }

    @RepeatSubmit(message = "开关检测点那么快干啥")
    @ApiOperation("补货开关检测(仅工厂测试调用)")
    @GetMapping("/restockTest")
    public Response<?> restockTest(@RequestParam("imei") String imei, @RequestParam("typeCode") String typeCode) throws InterruptedException {
        DeviceValidate.isPermission();
        boolean rs = true;
        if (ContainerTypeEnum.hasRestock(typeCode)) {
            rs = DeviceCommandEngine.executeCommand(new DeviceCommandDTO(DeviceEventEnum.FACTORY_TEST.name(),
                    DeviceCommandEnum.OPEN_RESTOCK.name(), imei));
        }
        if (rs)
            DeviceSpinService.validateCargoStatus(imei, typeCode);
        return ResponseHelper.handle(rs, "补货开关检测失败或超时");
    }

    @RepeatSubmit(message = "出货开关点那么快干啥")
    @ApiOperation("出货开关检测(仅工厂测试调用)")
    @GetMapping("/shippingTest")
    public Response<?> shippingTest(@RequestParam("imei") String imei, @RequestParam("typeCode") String typeCode) {
        DeviceValidate.isPermission();
        DeviceCommandEngine strategy = DeviceStrategyFactory.getStrategy(typeCode);
        Boolean b = strategy.shippingTest(imei);
        if (b)
            DeviceSpinService.validateShopStatus(imei, typeCode);
        return ResponseHelper.handle(b, "出货失败");
    }

    @RepeatSubmit
    @ApiOperation("根据二维码开补货仓(仅工厂测试调用)")
    @GetMapping("/restockOpen/{qrCode}")
    public Response<?> restockOpen(@PathVariable("qrCode") String qrCode) {
        DeviceValidate.isPermission();
        DeviceBindDTO bindMsg = DeviceInfoCache.getBindMsg(qrCode);
        if (bindMsg == null || !StringUtils.hasText(bindMsg.getImei()))
            throw new DeviceException(DeviceErrorEnum.CHECKED_212503, qrCode);
        return ResponseHelper.handle(DeviceCommandEngine.executeCommand(new DeviceCommandDTO(DeviceEventEnum.TEMPLATE_MODIFY.name(),
                DeviceCommandEnum.OPEN_RESTOCK.name(), bindMsg.getImei())), "根据二维码开补货仓失败");
    }

    @RepeatSubmit
    @ApiOperation("根据二维码开出货仓(仅工厂测试调用)")
    @GetMapping("/shippingOpen/{qrCode}")
    public Response<?> shippingOpen(@PathVariable("qrCode") String qrCode) {
        DeviceValidate.isPermission();
        ContainerDO container = cabinetService.getByQrcode(qrCode);
        CabinetValidate.checkAuthority(container.getSiteId(), container.getAgentId());
        ServiceException.throwException(DeviceCommandEngine.online(container.getChipImei()), "设备不在线");
        return ResponseHelper.handle(DeviceCommandEngine.executeCommand(new DeviceCommandDTO(DeviceEventEnum.TEMPLATE_MODIFY.name(),
                DeviceCommandEnum.OPEN_SHIPPING.name(), container.getChipImei(), Lists.newArrayList(new DeviceShoppingDTO(1, 1)))), "根据二维码开出货仓失败");
    }

    @ApiOperation("分页查询设备日志")
    @PostMapping("/list")
    public Response<List<DeviceEventVO>> list(@Valid @RequestBody DeviceEventParam records) {
        List<DeviceEventVO> list = deviceBusiness.list(records);
        return ResponseHelper.successWithPage(list, records.getTotal());
    }

    @ApiOperation("导出设备日志")
    @PostMapping("/export")
    public void export(@RequestBody DeviceEventParam records, HttpServletResponse response) {
        List<DeviceEventVO> list = deviceBusiness.list(records);
        ExcelUtil<DeviceEventVO> util = new ExcelUtil<>(DeviceEventVO.class);
        util.exportExcel(response, list, "设备日志");
    }

    @ApiOperation("根据IMEI码查看设备最后一次上报状态")
    @GetMapping("/getDeviceInfo/{imei}")
    public Response<?> getDeviceInfo(@PathVariable("imei") String imei) {
        return ResponseHelper.success(DeviceInfoCache.getInfo(imei, Objects.requireNonNull(
                ContainerTypeEnum.getClass(CabinetCache.getTypeCode(imei)), "根据imei查询为null")));
    }
}

package com.yunji.web.app.cabinet;

import com.yunji.aggregate.model.dto.container.CabinetParam;
import com.yunji.aggregate.model.vo.container.CabinetCellVO;
import com.yunji.aggregate.model.vo.container.CabinetStatisticsVO;
import com.yunji.aggregate.service.ContainerAggregateService;
import com.yunji.cabinet.business.CabinetBusiness;
import com.yunji.cabinet.business.MaintainBusiness;
import com.yunji.cabinet.business.TakeDeliveryBusiness;
import com.yunji.cabinet.cache.CabinetCache;
import com.yunji.cabinet.device.DeviceCommandEngine;
import com.yunji.cabinet.domain.ContainerTypeDO;
import com.yunji.cabinet.domain.TakeDeliveryInfoDO;
import com.yunji.cabinet.dto.CabinetScanCreateDTO;
import com.yunji.cabinet.dto.CapacityCeilingDTO;
import com.yunji.cabinet.dto.ContainerUpdateDTO;
import com.yunji.cabinet.dto.SetProductDTO;
import com.yunji.cabinet.dto.device.CabinetCargoInfoDTO;
import com.yunji.cabinet.params.RecordParam;
import com.yunji.cabinet.params.TakeDeliverParam;
import com.yunji.cabinet.service.impl.CabinetBaseService;
import com.yunji.cabinet.vo.ContainerProductVO;
import com.yunji.cabinet.vo.MaintainDetailVO;
import com.yunji.cabinet.vo.MaintainVO;
import com.yunji.cabinet.vo.TakeDeliveryVO;
import com.yunji.common.annotation.Anonymous;
import com.yunji.common.base.BaseController;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.constant.LogicCode;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.utils.JsonUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@Api(tags = "移动端-货柜信息")
@RequestMapping("/gateway/container")
public class AppContainerController extends BaseController {

    @Resource
    CabinetBusiness cabinetBusiness;

    @Resource
    ContainerAggregateService aggregateService;

    @Resource
    CabinetBaseService baseService;

    @Resource
    TakeDeliveryBusiness takeDeliveryBusiness;

    @Anonymous
    @ApiOperation("查看货柜类型code")
    @GetMapping("/getContainerType/{qrCode}")
    public Response<String> getContainerType(@PathVariable("qrCode") String code) {
        return ResponseHelper.success(CabinetCache.getTypeCode(cabinetBusiness.getImeiByQrcode(code)));
    }

    @Anonymous
    @ApiOperation("货柜类型列表")
    @GetMapping("/containerType/list")
    public Response<List<ContainerTypeDO>> getContainerTypeList() {
        List<ContainerTypeDO> list = baseService.typeList();
        return ResponseHelper.successWithPage(list);
    }

    /**
     * 查看货柜信息 + 货柜下多个商品 + 代理价格（接口调用前会校验设备是否在线、是否电压可用）
     *
     * 典型使用场景：
     * 1）用户扫码进入货柜页面，需要展示：货柜基本信息、商品列表、代理价格等
     * 2）由于该页面后续可能紧接着下单/开门/出货等动作，所以这里提前校验设备状态，避免“设备离线/电压不足导致后续失败”
     *
     * 关键点：
     * - 入参是货柜二维码 qrCode（前端扫码获得）
     * - 通过 qrCode 反查设备 IMEI（芯片码）
     * - 校验 IMEI 是否存在（防止空值引发后续 NPE 或业务错误）
     * - 校验设备在线（离线直接阻断，避免用户继续浏览/下单）
     * - 校验电压（电压不足可能导致出货失败/电机动作异常）
     * - 查询货柜+商品+代理价格（聚合数据）
     */

    @ApiOperation("查看货柜和多个商品以及代理价格(会校验是否在线)")
    @GetMapping("/listContainerProduct/{qrCode}")
    @Anonymous
    public Response<ContainerProductVO> listContainerProduct(@PathVariable("qrCode") String code) {

        // =========================
        // 1）打印请求入参：二维码
        // =========================
        // 目的：线上排查问题时能快速定位“哪个二维码导致的问题”
        log.info("【listContainerProduct】接收到请求，QR Code: {}", code);

        // =========================
        // 2）二维码反查设备IMEI（芯片码）
        // =========================
        // 业务意义：
        // - 设备侧通信/在线状态/电压等，都需要通过 IMEI 定位具体设备
        // - qrCode 是“业务外壳标识”，IMEI 是“设备通信标识”
        String imei = cabinetBusiness.getImeiByQrcode(code);

        // =========================
        // 3）校验IMEI是否存在
        // =========================
        // 防御性编程：避免 imei 为空导致后续 validateOnline/isVolt/getContainerProductByImei 出现空指针或错误行为
        // StringUtils.hasLength：只要不是 null 且长度>0 即返回 true（也能过滤掉空字符串）
        if (!StringUtils.hasLength(imei)) {
            // 记录错误日志：方便排查是“二维码未绑定设备”还是“数据异常”
            log.error("【listContainerProduct】未找到对应的IMEI, QR Code: {}", code);

            // 抛业务异常：阻断流程
            // throwException(true, msg)：true 表示一定抛异常（你们封装的断言式写法）
            ServiceException.throwException(true, "qrcode:" + code + ",没有找到对应imei");
        }

        // =========================
        // 4）校验设备是否在线
        // =========================
        // 业务意义：
        // - 用户如果看到商品页，通常会进行下单/出货/开门等操作
        // - 设备离线时继续展示商品会引发大量“支付成功但出不了货”的客诉风险
        // - 所以这里前置校验在线状态，不在线直接返回异常
        log.info("【listContainerProduct】验证设备是否在线, IMEI: {}", imei);
        DeviceCommandEngine.validateOnline(imei);

        // =========================
        // 5）校验设备电压
        // =========================
        // 业务意义：
        // - 电压不足可能导致：电机无法转动、锁打不开、出货失败、通信不稳定
        // - 提前校验可以避免用户继续操作造成损失/客诉
        // - isVolt(imei)：从命名看是“校验电压是否满足阈值”，不满足可能抛 DeviceException/ServiceException
        log.info("【listContainerProduct】验证设备电压, IMEI: {}", imei);
        DeviceCommandEngine.isVolt(imei);

        // =========================
        // 6）查询货柜商品信息 + 代理价格（聚合数据）
        // =========================
        // cabinetBusiness.getContainerProductByImei(imei)：
        // - 根据设备IMEI查询货柜基础信息（containerId、点位、营业状态等）
        // - 查询货柜下商品列表（多个商品、库存、价格等）
        // - 计算/加载代理价格（代理商不同价格策略不同）
        // 注意：这里一般会访问数据库/缓存/聚合服务，可能是相对耗时操作，所以前面先做在线/电压校验是合理的
        log.info("【listContainerProduct】获取货柜商品信息, IMEI: {}", imei);
        ContainerProductVO containerProduct = cabinetBusiness.getContainerProductByImei(imei);

        // =========================
        // 7）返回统一响应
        // =========================
        // ResponseHelper.success(...)：封装成统一成功响应结构
        // containerProduct：包含货柜信息、商品信息、代理价格等数据
        return ResponseHelper.success(containerProduct);
    }

    @Anonymous
    @ApiOperation("用户扫码记录添加")
    @PutMapping("/createScanMsg")
    public Response<?> createScanMsg(@RequestBody @Valid CabinetScanCreateDTO dto) {
        log.info("CabinetScanCreateDTO:{}", JsonUtil.toJsonString(dto));
        return ResponseHelper.handle(cabinetBusiness.createScanMsg(dto), "扫码记录统计失败").withDataId(dto.getScanCode());
    }

    @ApiOperation("员工根据二维码获取货柜信息")
    @GetMapping("/{qrCode}")
    public Response<CabinetStatisticsVO> container(@PathVariable("qrCode") String code) {
        CabinetStatisticsVO cabinet = aggregateService.selectContainerByCode(code);
        return ResponseHelper.success(cabinet);
    }

    @DeleteMapping("/delete/{ids}")
    @ApiOperation("app删除货柜信息")
    public Response<String> delete(@PathVariable Long... ids) {
        cabinetBusiness.delete(ids);
        return ResponseHelper.success("删除成功");
    }

    @ApiOperation("员工端删除货柜")
    @DeleteMapping("/{qrCode}")
    public Response<String> delete(@PathVariable("qrCode") String code) {
        cabinetBusiness.deleteByCode(code);
        return ResponseHelper.success("删除成功");
    }

    @ApiOperation("获取容量上限")
    @GetMapping("/getCapacityCeiling")
    public Response<Integer> getCapacityCeiling(CapacityCeilingDTO dto) {
        return ResponseHelper.success(cabinetBusiness.getCapacityCeiling(dto));
    }

//    @ApiOperation("更换商品")
//    @PostMapping("/changeProduct")
//    public Response<String> changeProduct(@RequestBody SetProductDTO dto) {
//        cabinetBusiness.changeProduct(dto);
//        return ResponseHelper.success("更换成功");
//    }

    @ApiOperation("检测电压/电量")
    @GetMapping("/checkVolt/{qrcode}")
    public Response<?> checkVolt(@PathVariable("qrcode") String qrcode) {
        cabinetBusiness.checkVolt(qrcode);
        return ResponseHelper.success();
    }

    @ApiOperation("获取检测数量")
    @GetMapping("/monitorQuantity")
    public Response<List<CabinetCargoInfoDTO>> monitorQuantity(@RequestParam("maintainCode") String maintainCode, @RequestParam("imei") String imei) {
        return ResponseHelper.success(cabinetBusiness.monitorQuantity(maintainCode, imei));
    }

    @PostMapping("/list")
    @ApiOperation("分页查询货柜")
    public Response<List<CabinetStatisticsVO>> search(@RequestBody @Valid CabinetParam cabinetParam) {
        cabinetParam.setBindSearch(LogicCode.NO);
        List<CabinetStatisticsVO> list = aggregateService.searchCabinet(cabinetParam);
        return ResponseHelper.successWithPage(list);
    }

    @ApiOperation("货柜详细信息")
    @GetMapping(value = "/getInfo/{containerId}")
    public Response<CabinetStatisticsVO> getInfo(@PathVariable("containerId") Long containerId) {
        return ResponseHelper.success(aggregateService.selectCabinet(containerId));
    }

    @ApiOperation("根据货柜ID获取货柜格子")
    @GetMapping(value = "/getCellsByContainerId/{containerId}")
    public Response<List<CabinetCellVO>> getCellsByContainerId(@PathVariable("containerId") Long containerId) {
        return ResponseHelper.success(aggregateService.getCellsByContainerId(containerId));
    }

    @Resource
    MaintainBusiness business;

    @ApiOperation("补货记录列表")
    @PostMapping("/maintainList")
    public Response<List<MaintainVO>> maintainList(@RequestBody RecordParam param) {
        return ResponseHelper.successWithPage(business.searchPageList(param));
    }

    @ApiOperation("补货详情")
    @GetMapping("/getMaintainInfo/{maintainCode}")
    public Response<List<MaintainDetailVO>> maintainInfo(@PathVariable String maintainCode) {
        return ResponseHelper.success(business.getMaintainInfo(maintainCode));
    }

    @ApiOperation("取货记录列表")
    @PostMapping("/takeDeliveryList")
    public Response<List<TakeDeliveryVO>> takeDeliveryList(@RequestBody RecordParam param) {
        return ResponseHelper.successWithPage(business.takeDeliveryLIst(param));
    }

    @ApiOperation("取货详情")
    @GetMapping("/getTakeDeliveryInfo")
    public Response<List<TakeDeliveryInfoDO>> getTakeDeliveryInfo(TakeDeliverParam param) {
        return ResponseHelper.successWithPage(takeDeliveryBusiness.getInfoList(param));
    }

    @ApiOperation("修改货柜")
    @PostMapping("/appUpdateContainer")
    public Response<?> appUpdateContainer(@RequestBody ContainerUpdateDTO dto) {
        cabinetBusiness.appUpdateContainer(dto);
        return ResponseHelper.success();
    }

    @ApiModelProperty("批量设置商品/单个的也调用这个")
    @PostMapping("/batchSetProduct")
    public Response<String> batchSetProduct(@RequestBody SetProductDTO dto) {
        cabinetBusiness.batchSetProduct(dto);
        return ResponseHelper.success("操作成功");
    }

    @ApiModelProperty("移动端验证空接口")
    @PostMapping("/validateStatus")
    @Anonymous
    public Response<String> validateStatus() {
        return ResponseHelper.success(null);
    }

}
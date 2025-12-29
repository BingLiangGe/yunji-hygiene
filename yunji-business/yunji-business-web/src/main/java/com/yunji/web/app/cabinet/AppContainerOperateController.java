package com.yunji.web.app.cabinet;

import com.google.common.collect.Lists;
import com.yunji.aggregate.model.dto.container.CabinetParam;
import com.yunji.aggregate.model.vo.container.CabinetViewVO;
import com.yunji.aggregate.service.ContainerAggregateService;
import com.yunji.cabinet.business.CabinetBusiness;
import com.yunji.cabinet.business.CabinetOperateBusiness;
import com.yunji.cabinet.device.ContainerTypeEnum;
import com.yunji.cabinet.device.DeviceCommandEngine;
import com.yunji.cabinet.device.DeviceCommandEnum;
import com.yunji.cabinet.device.DeviceEventEnum;
import com.yunji.cabinet.dto.CabinetBindDTO;
import com.yunji.cabinet.dto.CabinetCargoDTO;
import com.yunji.cabinet.dto.CabinetDTO;
import com.yunji.cabinet.dto.device.DeviceCommandDTO;
import com.yunji.cabinet.dto.device.DeviceShoppingDTO;
import com.yunji.cabinet.vo.CabinetScanVO;
import com.yunji.common.annotation.RepeatSubmit;
import com.yunji.common.base.BaseController;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.utils.StringUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.List;


/**
 * @version 1.0
 * @Project yunji-hygiene
 * @Package com.yunji.app.user
 * @FileName GateWayScanCodeController.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-04-12 15:30:48
 * @Description 货柜操作交互
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * HuaAo				2024-04-12 15:30:48		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@RestController
@Api(tags = "移动端-货柜操作")
@RequestMapping("/gateway/operate")
@Slf4j
public class AppContainerOperateController extends BaseController {
    @Resource
    CabinetOperateBusiness business;

    @Resource
    CabinetBusiness cabinetBusiness;

    @Resource
    ContainerAggregateService aggregateService;

    @ApiOperation("1.员工端扫码判断是否有权限进行操作")
    @PostMapping("scanCodeAuthentication")
    public Response<CabinetScanVO> scanCodeAuthentication(@RequestParam("qrcode") String qrcode) {
        CabinetScanVO vo = business.selectCabinet(qrcode);
        return ResponseHelper.success(vo);
    }

    @ApiOperation("2.员工端扫码绑定货柜")
    @PostMapping("scanCodeBindContainer")
    @RepeatSubmit
    public Response<String> scanCodeBindContainer(@RequestBody @Valid CabinetBindDTO cabinet) {
        business.bindCabinet(cabinet);
        return ResponseHelper.success("绑定成功");
    }

    @ApiOperation("3.员工端扫码之后根据上传的序号打开对应格子")
    @PostMapping("scanCodeOpenContainer")
    @RepeatSubmit
    public Response<String> scanCodeOpenContainer(@RequestParam("qrcode") String qrcode, @RequestParam("ordinals") String ordinals) {
        return ResponseHelper.success(business.openedCabinet(qrcode, ordinals));
    }

    /**
     * 员工端扫码后：关闭货柜接口（补货流程的“收口”动作）
     *
     * 典型场景：
     * 1）员工在补货界面修改各格子数量（+N 或 -N，通常补货是 +N）
     * 2）员工关闭补货舱门并点击“完成/关闭”
     * 3）后台需要：校验舱门关闭 + 校验补货记录存在 + 写入补货明细 + 更新库存/格子数量 + 产生通知
     */
    @ApiOperation("4.员工端扫码后关闭货柜接口/补货")
    @PostMapping("scanCodeCloseContainer")
    @RepeatSubmit(interval = 2000) // 防重复提交：2秒内重复点击只允许一次（避免重复写补货明细/重复扣加库存）
    public Response<String> scanCodeCloseContainer(@Valid @RequestBody CabinetCargoDTO dto) {

        // 业务执行入口：调用 business.closedCabinet(dto)
        // 成功返回 "关闭成功"，失败抛异常，由全局异常处理器统一转 Response
        return ResponseHelper.success(business.closedCabinet(dto));
    }

    @ApiOperation("5.员工扫码查看货柜")
    @PostMapping("scanCodeViewContainer")
    public Response<CabinetScanVO> scanCodeViewContainer(@RequestParam("qrcode") String qrcode) {
        return ResponseHelper.success(business.viewContainer(qrcode));
    }


    @ApiOperation("6.员工查看货柜列表")
    @GetMapping("viewContainerList")
    public Response<List<CabinetViewVO>> viewContainerList(CabinetParam param) {
        List<CabinetViewVO> list = aggregateService.viewContainerList(param);
        return ResponseHelper.successWithPage(list);
    }

    @ApiOperation("7.员工查看货柜详情")
    @PostMapping("viewContainerInfo")
    public Response<CabinetScanVO> viewContainerInfo(@RequestBody CabinetDTO dto) {
        return ResponseHelper.success(business.viewContainerInfo(dto));
    }

//    @ApiOperation("8.员工修改货柜")
//    @PostMapping("updateContainer")
//    public Response<String> updateContainer(@RequestBody ContainerDO cabinet) {
//        business.update(cabinet);
//        return ResponseHelper.success("修改成功");
//    }


    @ApiOperation("10.取出全部商品")
    @PostMapping("takeAllProduct")
    public Response<String> takeAllProduct(@RequestParam("containerId") Long containerId) {
        business.takeAllProduct(containerId);
        return ResponseHelper.success("取出成功");
    }

//    @ApiOperation("11.取出单个商品")
//    @PostMapping("takeOneProduct")
//    public Response<String> takeOneProduct(@RequestParam("containerId") Long containerId, @RequestParam("ordinal") Integer ordinal) {
//        business.takeOneProduct(containerId, ordinal);
//        return ResponseHelper.success("去除成功");
//    }

    @ApiOperation("12.解绑货柜")
    @PostMapping("unbindCabinet")
    public Response<String> unbindCabinet(@RequestParam("qrcode") String qrcode) {
        business.unbindCabinet(qrcode);
        return ResponseHelper.success();
    }

    @ApiOperation("13.单独打开补货门")
    @PostMapping("/openRestock")
    public Response<String> openRestock(@RequestParam("imei") String imei, @RequestParam("typeCode") String typeCode) {
        if (ContainerTypeEnum.hasRestock(typeCode)) {
            DeviceCommandEngine.executeCommand(new DeviceCommandDTO(DeviceEventEnum.FACTORY_TEST.name(),
                    DeviceCommandEnum.OPEN_RESTOCK.name(), imei));
        }
        return ResponseHelper.success();
    }

    @ApiOperation("14.调货柜在线")
    @GetMapping("/onlineContainer")
    public Response<String> onlineContainer(@RequestParam("imei") String imei) {
        DeviceCommandEngine.online(imei);
        return ResponseHelper.success();
    }

    @RepeatSubmit
    @ApiOperation("15.根据二维码开出货仓")
    @GetMapping("/shippingOpen/{qrCode}")
    public Response<?> shippingOpen(@PathVariable("qrCode") String qrCode) {
        return ResponseHelper.handle(DeviceCommandEngine.executeCommand(new DeviceCommandDTO(DeviceEventEnum.TEMPLATE_MODIFY.name(),
                DeviceCommandEnum.OPEN_SHIPPING.name(), cabinetBusiness.getImeiByQrcode(qrCode), Lists.newArrayList(new DeviceShoppingDTO(1, 1)))), "根据二维码开出货仓失败");
    }

    @ApiOperation("16.货柜替换前置二维码")
    @PostMapping("/replaceQrcodeByCode")
    public Response<?> replaceQrcodeByCode(@RequestParam("oldCode") String oldCode,
                                                @RequestParam("newCode") String newCode) {
        // 1) 非空校验
        if (StringUtils.isBlank(oldCode) || StringUtils.isBlank(newCode)) {
            return ResponseHelper.failure("oldCode/newCode 不能为空");
        }
        // 2) 去首尾空格
        oldCode = oldCode.trim();
        newCode = newCode.trim();

        // 4) 新旧一致，直接返回
        if (StringUtils.equals(oldCode, newCode)) {
            return ResponseHelper.success("无需更换：新旧二维码一致");
        }
        // 5) 调业务处理
        cabinetBusiness.replaceByCode(oldCode, newCode);
        return ResponseHelper.success("更换成功");
    }


    @ApiOperation("17.扫IMEI码返回二维码")
    @PostMapping("/scanCodeViewContainerByImei")
    public Response<String> scanCodeViewContainerByImei(
            @RequestParam("imei") String imei) {
        // 1) 非空校验
        if (StringUtils.isBlank(imei)) {
            return ResponseHelper.failure("imei不能为空");
        }
        // 2) 去首尾空格
        final String normalized = imei.trim();
        log.info("scanCodeViewContainerByImei | imei={}", normalized);
        String qrcode = business.scanCodeViewContainerByImei(normalized);
        return ResponseHelper.success(qrcode);
    }

}
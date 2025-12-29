package com.yunji.web.app.cabinet;

import com.yunji.aggregate.model.dto.container.CabinetTemplateParams;
import com.yunji.aggregate.model.dto.container.CabinetUseTemplateParam;
import com.yunji.aggregate.model.vo.container.CabinetTemplateVO;
import com.yunji.aggregate.model.vo.container.ContainerUseTemplateVO;
import com.yunji.aggregate.service.ContainerAggregateService;
import com.yunji.cabinet.business.CabinetTemplateBusiness;
import com.yunji.cabinet.domain.CabinetTemplateDO;
import com.yunji.cabinet.dto.TemplateDTO;
import com.yunji.cabinet.vo.TemplateVO;
import com.yunji.common.base.BaseController;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;


/**
 * @Project yunji-hygiene
 * @Package com.yunji.web.cabinet
 * @FileName GateWayCabinetTemplateController.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * @Company com
 * @Version 1.0
 * @Since JDK1.8.0_201
 * @CreateTime 2024-06-10 22:48:18
 * @Description 移动端-商品模板信息
 * @Modification History
 * Author					History Time			Version			Description
 * -------------------------------------------------------------------------------
 * HuaAo0803@163.com	2024-06-10 22:48:18		1.0				1.0
 */
@RestController
@Api(tags = "移动端-商品模板信息")
@RequestMapping("/gateway/template")
public class AppContainerTemplateController extends BaseController {
    @Resource
    private CabinetTemplateBusiness templateBusiness;

    @Resource
    private ContainerAggregateService aggregateService;

    @ApiOperation("查询货柜使用模板列表")
    @GetMapping("containerTemplateList")
    public Response<List<ContainerUseTemplateVO>> containerTemplateList(CabinetUseTemplateParam param) {
        return ResponseHelper.successWithPage(aggregateService.containerTemplateList(param));
    }

    @ApiOperation("查询模板管理列表")
    @GetMapping("/list")
    public Response<List<CabinetTemplateVO>> search(CabinetTemplateParams template) {
        List<CabinetTemplateVO> list = aggregateService.searchTemplateVOList(template);
        return ResponseHelper.successWithPage(list);
    }

    @ApiOperation("查看模板详情")
    @GetMapping("/getInfo/{templateId}")
    public Response<TemplateVO> getInfo(@PathVariable("templateId") Long templateId) {
        return ResponseHelper.success(templateBusiness.selectTemplateVOById(templateId));
    }

    @ApiOperation("新增模板管理")
    @PostMapping
    public Response<Long> add(@RequestBody CabinetTemplateDO template) {
        return ResponseHelper.success(templateBusiness.create(template));
    }

    @ApiOperation("修改模板管理")
    @PutMapping
    public Response<String> update(@RequestBody TemplateDTO template) {
        Assert.isTrue(templateBusiness.update(template), "编辑失败");
        return ResponseHelper.success("编辑成功");
    }

    @ApiOperation("删除模板管理")
    @DeleteMapping("/{ids}")
    public Response<String> remove(@PathVariable Long... ids) {
        templateBusiness.delete(ids);
        return ResponseHelper.success("删除成功");
    }

}
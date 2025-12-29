package com.yunji.web.app.base;

import com.yunji.aggregate.model.dto.base.SiteParam;
import com.yunji.aggregate.model.vo.base.SiteStatisticsVO;
import com.yunji.aggregate.service.BaseAggregateService;
import com.yunji.base.business.SiteBusiness;
import com.yunji.base.dto.SiteDTO;
import com.yunji.base.vo.DefaultCreateVO;
import com.yunji.base.vo.SiteInfoVO;
import com.yunji.common.annotation.Log;
import com.yunji.common.base.BaseController;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.enums.common.BusinessType;
import com.yunji.common.model.domain.SiteDO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @Project yunji-hygiene
 * @Package com.yunji.app.user
 * @FileName GateWaySiteController.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * @Company com
 * @Version 1.0
 * @Since JDK1.8.0_201
 * @CreateTime 2024-06-10 23:48:07
 * @Description 移动端-网点管理交互
 * @Modification History
 * Author					History Time			Version			Description
 * -------------------------------------------------------------------------------
 * HuaAo0803@163.com	2024-06-10 23:48:07		1.0				1.0
 */
@RestController
@Api(tags = "移动端-网点管理")
@RequestMapping("/gateway/site")
public class AppSiteController extends BaseController {

    @Resource
    SiteBusiness business;

    @Resource
    private BaseAggregateService baseAggregate;

    @ApiOperation("员工可绑定网点")
    @GetMapping("/list")
    public Response<List<SiteDO>> search() {
        List<SiteDO> list = business.currentStaffSite();
        return ResponseHelper.successWithPage(list);
    }

    @ApiOperation("查询网点列表")
    @GetMapping("/siteList")
    public Response<List<SiteStatisticsVO>> siteList(@Valid SiteParam param) {
        List<SiteStatisticsVO> list = baseAggregate.siteList(param);
        return ResponseHelper.successWithPage(list);
    }

    @ApiOperation("获取网点详细信息")
    @GetMapping(value = "/{id}")
    public Response<SiteInfoVO> getInfo(@PathVariable("id") Long id) {
        return ResponseHelper.success(business.getSiteInfoVO(id));
    }

    @ApiOperation("新增网点")
    @Log(title = "网点", businessType = BusinessType.INSERT)
    @PostMapping
    public Response<DefaultCreateVO> create(@RequestBody SiteDTO dto) {
        return ResponseHelper.success(business.create(dto));
    }

    @ApiOperation("修改网点")
    @PutMapping
    public Response<String> update(@RequestBody SiteDTO dto) {
        business.update(dto);
        return ResponseHelper.success();
    }

    @ApiOperation("删除网点")
    @DeleteMapping("/{ids}")
    public Response<String> remove(@PathVariable Long... ids) {
        business.delete(ids);
        return ResponseHelper.success();
    }

    @ApiOperation("网点修改登录状态")
    @PutMapping("/changeLoginStatus/{siteId}/{status}")
    public Response<String> changeLoginStatus(@PathVariable("siteId") Long siteId, @PathVariable("status") Integer status) {
        business.changeLoginStatus(siteId, status);
        return ResponseHelper.success("修改成功");
    }
}
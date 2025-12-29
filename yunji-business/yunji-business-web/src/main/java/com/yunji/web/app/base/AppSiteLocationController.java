package com.yunji.web.app.base;

import com.yunji.aggregate.model.dto.analysis.SiteLocationStatisticsParam;
import com.yunji.aggregate.model.vo.base.SiteLocationStatisticsVO;
import com.yunji.aggregate.service.BaseAggregateService;
import com.yunji.base.business.SiteLocationBusiness;
import com.yunji.base.dto.DeployStaffDTO;
import com.yunji.base.dto.SiteLocationDTO;
import com.yunji.base.params.SiteLocationParam;
import com.yunji.base.vo.DeployStaffVO;
import com.yunji.base.vo.SiteLocationVO;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@Api(tags = "移动端-点位管理")
@RequestMapping("/gateway/location")
public class AppSiteLocationController {

    @Resource
    private SiteLocationBusiness business;

    @Resource
    private BaseAggregateService aggregateService;

    @ApiOperation("根据belongId获取点位列表(如果是代理需要传网点id)")
    @GetMapping("/getLocationList")
    public Response<List<SiteLocationVO>> getLocationList(SiteLocationParam param) {
        return ResponseHelper.successWithPage(business.getLocationList(param), param.getTotal());
    }

    @ApiOperation("多条件点位列表(如果是员工只能看自己的)(非员工就看部门下的数据)")
    @GetMapping("/list")
    public Response<List<SiteLocationStatisticsVO>> list(@Valid SiteLocationStatisticsParam param) {
        return ResponseHelper.successWithPage(aggregateService.getSiteLocationVOList(param));
    }

    @ApiOperation("获取详情")
    @GetMapping("/getInfo/{id}")
    public Response<SiteLocationVO> getInfo(@PathVariable Long id) {
        return ResponseHelper.success(business.getInfo(id));
    }


    @ApiOperation("新增点位")
    @PostMapping("/create")
    public Response<Long> create(@RequestBody @Valid SiteLocationDTO dto) {
        return ResponseHelper.success(business.create(dto));
    }

    @ApiOperation("修改点位")
    @PutMapping("/update")
    public Response<String> update(@RequestBody @Valid SiteLocationDTO dto) {
        business.update(dto);
        return ResponseHelper.success("修改成功");
    }

    @ApiOperation("删除点位")
    @DeleteMapping("/delete/{ids}")
    public Response<String> delete(@PathVariable Long... ids) {
        business.delete(ids);
        return ResponseHelper.success("删除成功");
    }

    @ApiOperation("分配员工")
    @PostMapping("/deployStaff")
    public Response<String> deployStaff(@RequestBody DeployStaffDTO dto) {
        business.deployStaff(dto);
        return ResponseHelper.success("分配成功");
    }

    @ApiOperation("移除员工")
    @PostMapping("/removeStaff")
    public Response<String> removeStaff(@RequestBody DeployStaffDTO dto) {
        business.removeStaff(dto);
        return ResponseHelper.success("移除成功");
    }

    @ApiOperation("查询分配员工ID")
    @GetMapping("/getDeployStaffIds/{id}")
    public Response<List<DeployStaffVO>> getDeployStaffIds(@PathVariable Long id) {
        return ResponseHelper.success(business.getDeployStaffIds(id));
    }

    @ApiOperation("根据员工获取点位列表")
    @GetMapping("/getLocationByStaffId/{staffId}")
    public Response<List<SiteLocationVO>> getLocationByStaffId(@PathVariable Long staffId) {
        return ResponseHelper.success(business.getLocationByStaffId(staffId));
    }

}

package com.yunji.web.app.base;

import com.yunji.aggregate.model.dto.base.StaffParam;
import com.yunji.aggregate.model.vo.base.StaffStatisticsVO;
import com.yunji.aggregate.service.BaseAggregateService;
import com.yunji.base.business.StaffBusiness;
import com.yunji.base.dto.StaffDTO;
import com.yunji.base.vo.StaffVO;
import com.yunji.common.base.BaseController;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.model.domain.StaffDO;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.system.context.SystemContext;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * Author					History Time			Version			Description
 * -------------------------------------------------------------------------------
 * HuaAo0803@163.com	2024-06-10 22:21:45		1.0				1.0
 */
@RestController
@Api(tags = "移动端-员工操作")
@RequestMapping("/gateway/staff")
public class AppStaffController extends BaseController {
    @Resource
    StaffBusiness business;

    @Resource
    BaseAggregateService aggregateService;

    @ApiOperation("获取当前登录员工的信息")
    @GetMapping("/getStaffInfo")
    public Response<StaffVO> getStaffInfo() {
        return ResponseHelper.success(business.selectStaffById(SystemContext.getUser().getUserId()));
    }

    @ApiOperation("人工审核")
    @GetMapping("/manualCheck")
    public Response<String> manualCheck(@RequestParam("check") Integer check) {
        redisCache.set("AUDIT:", check == 1);
        return ResponseHelper.success("操作成功");
    }

    @ApiOperation("取审核结果")
    @GetMapping("getCheckResult")
    public Response<Boolean> getCheckResult() {
        Boolean result = redisCache.get("AUDIT:");
        Assert.isTrue(BeanUtils.isNotNull(result), "取出失败");
        return ResponseHelper.success(result);
    }

    @ApiOperation("查询员工列表")
    @GetMapping("/list")
    public Response<List<StaffStatisticsVO>> list(@Valid StaffParam param) {
        List<StaffStatisticsVO> list = aggregateService.staffList(param);
        return ResponseHelper.successWithPage(list);
    }

    @ApiOperation("获取员工详细信息")
    @GetMapping(value = "/{id}")
    public Response<StaffDO> getInfo(@PathVariable("id") Long id) {
        return ResponseHelper.success(business.select(id));
    }

    @ApiOperation("新增员工")
    @PostMapping
    public Response<Long> create(@RequestBody StaffDTO dto) {
        return ResponseHelper.success(business.create(dto));
    }

    @ApiOperation("修改员工")
    @PutMapping
    public Response<String> update(@Valid @RequestBody StaffDTO dto) {
        business.update(dto);
        return ResponseHelper.success("修改成功");
    }

    @ApiOperation("删除员工")
    @DeleteMapping("/{ids}")
    public Response<String> remove(@PathVariable Long... ids) {
        business.delete(ids);
        return ResponseHelper.success("删除成功");
    }

    @ApiOperation("员工修改登录状态")
    @PutMapping("/changeLoginStatus/{staffId}/{status}")
    public Response<String> changeLoginStatus(@PathVariable("staffId") Long staffId,
                                              @PathVariable("status") Integer status) {
        business.changeLoginStatus(staffId, status);
        return ResponseHelper.success("修改成功");
    }

    @ApiOperation("员工修改测试工厂权限状态")
    @PutMapping("/changeTestStatus/{staffId}/{testStatus}")
    public Response<String> changeTestStatus(@PathVariable("staffId") Long staffId,
                                             @PathVariable("testStatus") Integer testStatus) {
        business.changeTestStatus(staffId, testStatus);
        return ResponseHelper.success("修改成功");
    }
}
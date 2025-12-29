package com.yunji.web.pc.cabinet;

import com.yunji.cabinet.params.ContainerLimitParam;
import com.yunji.cabinet.service.impl.ContainerLimitService;
import com.yunji.cabinet.vo.ContainerLimitVO;
import com.yunji.common.annotation.Log;
import com.yunji.common.base.BaseController;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.enums.common.BusinessType;
import com.yunji.common.utils.ExcelUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@Api(tags = "管理端-货柜上限信息")
@RequestMapping("/container/limit")
public class ContainerLimitController extends BaseController {

    @Resource
    private ContainerLimitService service;

    /**
     * 查询货柜上限列表
     */
    @ApiOperation("查询货柜上限列表")
    @GetMapping("/list")
    public Response<List<ContainerLimitVO>> list(@Valid ContainerLimitParam param) {
        List<ContainerLimitVO> list = service.search(param);
        return ResponseHelper.successWithPage(list);
    }

    /**
     * 导出货柜上限列表
     */
    @ApiOperation("导出货柜上限列表")
    @Log(title = "货柜上限", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ContainerLimitParam param) {
        List<ContainerLimitVO> list = service.search(param);
        ExcelUtil<ContainerLimitVO> util = new ExcelUtil<ContainerLimitVO>(ContainerLimitVO.class);
        util.exportExcel(response, list, "货柜上限数据");
    }

    /**
     * 获取货柜上限详细信息
     */
    @ApiOperation("获取货柜上限详细信息")
    @GetMapping(value = "/{id}")
    public Response<ContainerLimitVO> getInfo(@PathVariable("id") Long id) {
        return ResponseHelper.success(service.select(id));
    }

//    /**
//     * 新增货柜上限
//     */
//    @ApiOperation("新增货柜上限")
//    @Log(title = "货柜上限", businessType = BusinessType.INSERT)
//    @PostMapping
//    public Response<Long> create(@RequestBody BrandDO brand) {
//        return ResponseHelper.success(service.create(brand));
//    }
//
//    /**
//     * 修改货柜上限
//     */
//    @ApiOperation("修改货柜上限")
//    @Log(title = "货柜上限", businessType = BusinessType.UPDATE)
//    @PutMapping
//    public Response<String> update(@RequestBody BrandDO brand) {
//        service.update(brand);
//        return ResponseHelper.success("修改成功");
//    }
//
//    /**
//     * 删除货柜上限
//     */
//    @ApiOperation("删除货柜上限")
//    @Log(title = "货柜上限", businessType = BusinessType.DELETE)
//    @DeleteMapping("/{ids}")
//    public Response<String> remove(@PathVariable Long... ids) {
//        service.delete(ids);
//        return ResponseHelper.success("删除成功");
//    }


}

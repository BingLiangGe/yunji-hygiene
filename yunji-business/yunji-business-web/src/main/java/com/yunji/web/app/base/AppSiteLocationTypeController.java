package com.yunji.web.app.base;

import com.yunji.base.business.SiteLocationBusiness;
import com.yunji.base.params.SiteLocationTypeParam;
import com.yunji.base.vo.SiteLocationTypeVO;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;


@RestController
@Api(tags = "移动端-点位类型")
@RequestMapping("gateway/location/type")
public class AppSiteLocationTypeController {

    @Resource
    private SiteLocationBusiness business;

    @ApiOperation("获取点位类型列表")
    @GetMapping("/list")
    public Response<List<SiteLocationTypeVO>> list(@Valid SiteLocationTypeParam params) {
        return ResponseHelper.successWithPage(business.searchLocationType(params), params.getTotal());
    }
}

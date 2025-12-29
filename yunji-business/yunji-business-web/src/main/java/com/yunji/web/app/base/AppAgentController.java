package com.yunji.web.app.base;

import com.yunji.base.business.AgentBusiness;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;

@Api(tags = "移动端-代理管理")
@RequestMapping("/gateway/agent")
@RestController
public class AppAgentController {

    @Resource
    private AgentBusiness business;

    @ApiOperation("获取代理分润比例")
    @GetMapping("/giveAwayLimit")
    public Response<BigDecimal> getAgentScaleRatio() {
        return ResponseHelper.success(business.getAgentScaleRatio());
    }

    @ApiOperation("代理修改登录状态")
    @PutMapping("/changeLoginStatus/{agentId}/{status}")
    public Response<String> changeLoginStatus(@PathVariable("agentId") Long agentId,
                                              @PathVariable("status") Integer status) {
        business.changeLoginStatus(agentId, status);
        return ResponseHelper.success("修改成功");
    }
}

package com.yunji.web.pc.system.monitor;

import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.model.bo.Server;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 服务器监控
 *
 * @author ruoyi
 */
@Api(tags = "服务器监控")
@RestController
@RequestMapping("/monitor/server")
public class ServerController {
    @ApiOperation("监控信息")
    //@PreAuthorize("@ss.hasPermi('monitor:server:list')")
    @GetMapping()
    public Response<Server> getInfo() throws Exception {
        Server server = new Server();
        server.copyTo();
        return ResponseHelper.success(server);
    }
}

package com.yunji.web.app.system;

import com.yunji.base.business.TextRecordBusiness;
import com.yunji.common.annotation.Anonymous;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Api(tags = "移动端-文本记录管理")
@RestController
@RequestMapping("/gateway/text")
public class AppTextRecordController {

    @Resource
    private TextRecordBusiness business;

    @Anonymous
    @ApiOperation("小程序获取隐私政策")
    @GetMapping("/privacyText")
    public Response<String> getPrivacyText(@RequestParam("textType") Integer textType) {
        return ResponseHelper.success(business.getPrivacyText(textType));
    }

}

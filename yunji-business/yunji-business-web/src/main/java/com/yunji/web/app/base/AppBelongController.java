package com.yunji.web.app.base;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.yunji.base.business.BalanceBusiness;
import com.yunji.base.cache.BaseCache;
import com.yunji.base.vo.BalanceVO;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.model.domain.AgentDO;
import com.yunji.common.model.domain.BelongDO;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.utils.StringUtils;
import com.yunji.order.context.generate.OrderDataCodeGenerate;
import com.yunji.system.context.SystemContext;
import com.yunji.system.context.SystemUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author : peter-zhu
 * @date : 2025/6/26 17:14
 * @description : TODO
 **/
@Api(tags = "移动端-belong(部门)和账户余额等信息相关")
@RequestMapping("/gateway/belong")
@RestController
public class AppBelongController {
    @Resource
    private BalanceBusiness balanceBusiness;

    @ApiOperation("查看当前用户的余额信息(包含可提现次数)")
    @GetMapping("/getCurrentBalance")
    public Response<?> getCurrentBalance() {
        Map<String, Object> rs = Maps.newHashMap();
        LoginInfo user = SystemContext.getUser();
        ServiceException.throwException(user == null, "当前登录账户为空");
        if (StringUtils.hasText(user.getOpenid())) {
            Long payoutTimes = SystemUtil.getCurrentValue(OrderDataCodeGenerate.generateTransfer(user.getOpenid()));
            rs.put("payoutTimes", payoutTimes);
        }
        rs.put("balance", balanceBusiness.getCurrentBalance());
        return ResponseHelper.success(rs);
    }

    //注意 员工获取数据来源不同
    @ApiOperation("APP钱包查询(可以看到当前部门的钱包记录)")
    @GetMapping("/balanceList")
    public Response<List<BalanceVO>> balanceList() {
        ServiceException.throwException(SystemContext.isCustomerOrStaff(), "员工和客户不能查看部门钱包列表");
        return ResponseHelper.success(balanceBusiness.balanceList());
    }


    @ApiOperation("获取当前登录人的特殊信息(为了前端特殊校验以及临时获取当前登录人的额外信息)")
    @GetMapping("/getCurrentMsg")
    public Response<Map<String, Object>> getCurrentMsg() {
        LoginInfo user = SystemContext.getUser();
        BelongDO belong = BaseCache.getBelong(user.getBelongId());
        int cooperateWay = -1;
        if (belong != null) {
            AgentDO agent = BaseCache.getAgent(belong.getAgentId());
            cooperateWay = agent == null ? -1 : agent.getCooperateWay();
        }
        return ResponseHelper.success(ImmutableMap.of(
                "userId", user.getUserId(),
                "userType", user.getUserType(),
                "belongId", user.getBelongId(),
                "cooperateWay", cooperateWay
        ));
    }
}

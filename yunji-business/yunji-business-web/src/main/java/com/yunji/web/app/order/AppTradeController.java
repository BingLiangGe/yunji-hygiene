package com.yunji.web.app.order;

import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.exception.ServiceException;
import com.yunji.order.business.PayoutBusiness;
import com.yunji.order.business.TradeBusiness;
import com.yunji.order.domain.PayoutDO;
import com.yunji.order.domain.TradeDO;
import com.yunji.order.dto.PayoutPageDTO;
import com.yunji.order.dto.TradeParam;
import com.yunji.order.vo.TradeBasicVO;
import com.yunji.order.vo.TradeVO;
import com.yunji.system.context.SystemContext;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2025/6/26 17:48
 * @description : TODO
 **/
@Api(tags = "交易查询相关接口")
@RequestMapping("/gateway/trade")
@RestController
public class AppTradeController {
    @Resource
    private TradeBusiness business;

    @Resource
    private PayoutBusiness payoutBusiness;

    @ApiOperation("钱包流水/交易明细列表")
    @PostMapping("/tradeList")
    public Response<List<TradeVO>> tradeList(@RequestBody TradeParam params) {
        List<TradeVO> list = business.tradeList(params);
        return ResponseHelper.successWithPage(list, params.getTotal());
    }

    @ApiOperation("查询提现列表")
    @PostMapping("/payoutList")
    public Response<List<PayoutDO>> payoutList(@Valid @RequestBody PayoutPageDTO payout) {
        List<PayoutDO> list = payoutBusiness.searchPayout(payout);
        return ResponseHelper.successWithPage(list);
    }

    @ApiOperation("查询个人的钱包流水/交易明细列表(网点 代理商 员工)")
    @PostMapping("/currentTradeList")
    public Response<List<TradeVO>> currentTradeList(@RequestBody TradeParam params) {
        Long userId = SystemContext.getUserId();
        ServiceException.throwException(userId == null, "当前登录人不存在");
        params.setCurrentUserId(userId);
        List<TradeVO> list = business.tradeList(params);
        return ResponseHelper.successWithPage(list, params.getTotal());
    }

    @ApiOperation("查询个人的提现列表(网点 代理商 员工)")
    @PostMapping("/currentPayoutList")
    public Response<List<PayoutDO>> currentPayoutList(@Valid @RequestBody PayoutPageDTO payout) {
        Long userId = SystemContext.getUserId();
        ServiceException.throwException(userId == null, "当前登录人不存在");
        payout.setCurrentUserId(userId);
        List<PayoutDO> list = payoutBusiness.searchPayout(payout);
        return ResponseHelper.successWithPage(list);
    }

    @ApiOperation("获取交易表的账户名(强行获取)")
    @GetMapping("/getAccountName")
    public Response<List<String>> getAccountName() {
        return ResponseHelper.success(business.getAccountName());
    }


    @ApiOperation("获取交易表的账户列表数据")
    @GetMapping("/getAccountNameList")
    public Response<List<TradeBasicVO>> getAccountNameList() {
        return ResponseHelper.success(business.getAccountNames());
    }

}
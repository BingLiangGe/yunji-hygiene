package com.yunji.order.business;

import com.yunji.base.business.BalanceBusiness;
import com.yunji.base.cache.BaseCache;
import com.yunji.base.dto.PayoutFieldDTO;
import com.yunji.common.base.BaseBusiness;
import com.yunji.common.enums.business.BalanceEventEnum;
import com.yunji.common.enums.business.BalanceEventTypeEnum;
import com.yunji.common.enums.business.TradeMode;
import com.yunji.common.enums.business.TradeTypes;
import com.yunji.common.enums.common.UserType;
import com.yunji.common.event.entity.BalanceAmountDTO;
import com.yunji.common.event.entity.BalanceEventDTO;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.model.domain.BelongDO;
import com.yunji.common.model.domain.SiteDO;
import com.yunji.common.model.domain.SysUserDO;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.trade.config.WechatPayConfig;
import com.yunji.common.trade.context.constant.PayCode;
import com.yunji.common.trade.entity.bo.TransferBO;
import com.yunji.common.trade.entity.dto.ApiResponseDTO;
import com.yunji.common.trade.enums.PayMode;
import com.yunji.common.trade.factory.ApiInterfaceFactory;
import com.yunji.common.utils.JsonUtil;
import com.yunji.common.utils.TimeUtils;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.order.business.delay.RedissonQueue;
import com.yunji.order.context.builder.PayoutBuilder;
import com.yunji.order.context.convert.PayoutConvert;
import com.yunji.order.context.convert.TradeConvert;
import com.yunji.order.context.generate.OrderDataCodeGenerate;
import com.yunji.order.domain.PayoutDO;
import com.yunji.order.domain.TradeDO;
import com.yunji.order.dto.PayoutCreateDTO;
import com.yunji.order.dto.PayoutPageDTO;
import com.yunji.order.emuns.PayoutStatusEnum;
import com.yunji.order.service.PayoutService;
import com.yunji.order.service.TradeService;
import com.yunji.system.context.SystemCache;
import com.yunji.system.context.SystemContext;
import com.yunji.system.context.SystemUtil;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * FileName:	PayoutBusiness.java
 * Copyright:	Copyright © 2024 云集互联 All Rights Reserved
 * Company:		云集互联
 * Create at:   2024-04-21 21:28:43
 * Description:
 * 用户提现业务处理
 * Modification History:
 * Author					Date					Version         Description
 * -------------------------------------------------------------------------------------
 * HuaAo0803@163.com	2024-04-21 21:28:43     1.0             1.0 Version
 */
@Component
public class PayoutBusiness extends BaseBusiness {
    @Resource
    private PayoutService payoutService;
    @Resource
    private TradeService tradeService;
    @Resource
    private WechatPayConfig wechatPayConfig;
    @Resource
    private RedissonQueue redissonQueue;
    @Resource
    private BalanceBusiness balanceBusiness;

    public List<PayoutDO> getDepositList(LocalDateTime time) {
        return payoutService.getDepositList(time);
    }

    public List<PayoutDO> searchPayout(PayoutPageDTO payout) {
        List<PayoutDO> payoutDOS = payoutService.searchPayout(payout);
        for (PayoutDO payoutDO : payoutDOS) {
            if (UserType.SITE.getCode().equals(payoutDO.getUserType())) {
                BelongDO belong = BaseCache.getBelong(payoutDO.getBelongId());
                SiteDO site = BaseCache.getSite(belong.getSiteId());
                if (site != null)
                    payoutDO.setCreateName(site.getSiteName() + "-" + site.getSiteContacts());
            }
        }
        return payoutDOS;
    }

    /**
     * @param id 提现ID
     * @return Payout 提现信息
     * @Title selectPayout
     * 获取提现记录
     * @Date 2024-04-22 01:06:44.234
     */
    public PayoutDO selectPayout(Long id) {
        return payoutService.selectPayout(id);
    }

    public PayoutDO selectPayout(String payCode) {
        return payoutService.selectPayout(payCode);
    }

    /**
     * @param vo 提现信息
     * @Title createPayout
     * 创建提现记录
     * @Date 2024-04-22 01:13:13.687
     */
    @Transactional
    public Long createPayout(PayoutCreateDTO vo) {
        logs.info("【创建提现】提现信息：{}", vo);
        LoginInfo info = SystemContext.getUser();
        ServiceException.throwException(BeanUtils.isNull(info.getBelongId()), "当前用户缺少账户信息");
        Long accountId = info.getAccountId();
        if (info.isAdmin()) {
            ServiceException.throwException(BeanUtils.isNull(vo.getBelongId()), "管理员提现必须指定账户");
            accountId = vo.getBelongId();
            BelongDO belong = BaseCache.getBelong(accountId);
            SysUserDO user = BaseCache.getUserByBelongId(accountId);
            info.setBelongId(belong.getBelongId());
            info.setUserId(belong.getUserId());
            info.setUserType(belong.getBelongType());
            info.setPhone(user.getUserName());
            info.setRealName(belong.getBelongName());
            info.setUsername(user.getUserName());
        }
        BalanceAmountDTO balance = balanceBusiness.getByAccountId(accountId);
        BigDecimal payoutAmount = vo.getTransferAmount();
        BigDecimal remainAmount = balance.getRemainAmount();
        logs.info("【创建提现】账户金额信息:{},剩余金额:{},提现金额:{}", balance, remainAmount, payoutAmount);
        ServiceException.throwException(payoutAmount.compareTo(remainAmount) > 0, "提现金额超过账户余额");
        PayoutDO payout = PayoutBuilder.builder().buildPayout(vo).buildUserInfo(info).build();
        payoutService.createPayout(payout);
        balanceBusiness.modifyBalance(new BalanceEventDTO(balance.getAccountType(), balance.getAccountId(), payoutAmount,
                payout.getPayCode(), BalanceEventTypeEnum.CREATE_TRANSFER.name()), BalanceEventEnum.R_DEDUCT_F_ADD);
        return payout.getPayoutId();
    }


    /**
     * @param ids 提现ID数组
     * @Title deletePayout
     * 删除提现记录
     * @Date 2024-04-22 01:06:50.678
     */
    public void deletePayout(Long[] ids) {
        payoutService.deletePayout(ids);
    }

    /**
     * @param payout 提现信息
     * @Title updatePayout
     * 更新提现记录
     * @Date 2024-04-22 01:06:47.205
     */
    public void updatePayout(PayoutDO payout) {
        payoutService.updatePayout(payout);
    }

    /**
     * @param id 提现ID数组
     * @Title closedPayout
     * 关闭提现申请
     * @Date 2024-04-22 01:06:50.678
     */
    public void closedPayout(Long id) {
        PayoutDO update = new PayoutDO();
        update.setPayoutId(id);
        update.setClosedTime(new Date());
        update.setApplyStatus(PayoutStatusEnum.CLOSED.getCode());
        payoutService.updatePayout(update);
    }


    public boolean rejectRefund(Long payoutId, String reason) {
        PayoutDO update = new PayoutDO();
        PayoutConvert.setAuditByLogin(update);
        update.setPayoutId(payoutId);
        update.setAuditRemark(reason);
        update.setApplyStatus(PayoutStatusEnum.REJECTED.getCode());
        PayoutDO payoutDO = payoutService.selectPayout(payoutId);
        BigDecimal amount = payoutDO.getAmount();
        balanceBusiness.modifyBalance(new BalanceEventDTO(payoutDO.getUserType(), payoutDO.getAccountId(), amount,
                payoutDO.getPayCode(), BalanceEventTypeEnum.REJECT_TRANSFER.name()), BalanceEventEnum.R_ADD_F_DEDUCT);
        return payoutService.updatePayout(update);
    }

    /**
     * @param payoutId 提现ID
     * @Title auditPayout
     * 审核提现
     * @Date 2024-04-22 01:06:57.651
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean auditPayout(Long payoutId) {
        logs.info("【提现审核】提现ID:{}", payoutId);
        PayoutDO payoutDO = payoutService.selectPayout(payoutId);
        PayoutDO update = new PayoutDO();
        update.setPayoutId(payoutId);
        ApiResponseDTO dto = ApiInterfaceFactory.getPaymentsStrategy(payoutDO.getChannel()).transfer(TransferBO.builder()
                .transferNums(1).transferNO(payoutDO.getPayoutCode()).transferAmount(payoutDO.getAmount())
                .payee(payoutDO.getPayoutRealName()).payeeSign(payoutDO.getPayoutAccount()).transferRemark("转账").build());
        if (dto.isSuccess()) {
            update.setApplyStatus(PayoutStatusEnum.DEPOSIT.getCode());
        } else {
            balanceBusiness.modifyBalance(new BalanceEventDTO(payoutDO.getUserType(), payoutDO.getAccountId(), payoutDO.getAmount(),
                    payoutDO.getPayoutCode(), BalanceEventTypeEnum.FAILED_TRANSFER.name()), BalanceEventEnum.R_ADD_F_DEDUCT);
            update.setApplyStatus(PayoutStatusEnum.FAILURE.getCode());
            update.setAuditRemark(dto.getFailReason());
        }
        update.setAuditTime(new Date());
        return payoutService.updatePayout(update);
    }

    /**
     * @Title callback
     * @Desc 转账业务回调处理
     * @Date 2024-04-23 14:31:33.478
     */
    @Transactional(rollbackFor = Exception.class)
    public void callback(ApiResponseDTO res) {
        String payoutCode = res.getTradeNo();
        String payCode = res.getApiCode();
        PayoutDO payout = payoutService.selectPayout(payoutCode);
        if (PayoutStatusEnum.DEPOSIT.getCode().equals(payout.getApplyStatus())) {
            logs.info("【提现转账回调】开始提现{},payCode:{},payoutCode:｛｝", payCode, payoutCode);
            if (res.isSuccess()) {
                logs.info("ApiCallbackBusiness wechatTransferCallback success payCode:{}", payCode);
                PayoutDO update = new PayoutDO();
                update.setPayoutId(payout.getPayoutId());
                update.setFinishTime(new Date());
                update.setApplyStatus(PayoutStatusEnum.SUCCESS.getCode());
                update.setPayCode(payCode);
                Date apiTime = res.getApiTime();
                update.setPayTime(apiTime);
                BigDecimal amount = payout.getAmount();
                TradeDO trade = TradeConvert.convertByPayout(payout);
                trade.setUserId(payout.getUserId());
                trade.setTradeType(TradeTypes.PURSE_PAYOUTS.getCode());
                trade.setTradeMode(TradeMode.PAYOUT.getCode());
                trade.setApiCode(payCode);
                trade.setApiTime(apiTime);
                tradeService.createTrade(trade);
                payoutService.updatePayout(update);
                balanceBusiness.modifyBalance(new BalanceEventDTO(payout.getUserType(), payout.getAccountId(), amount,
                        payoutCode, BalanceEventTypeEnum.SUCCESS_TRANSFER.name(), true, 2), BalanceEventEnum.F_DEDUCT);
                logs.info("【提现转账回调】提现成功{},金额:{}", JsonUtil.toJsonString(update), amount);
            } else {
                // 失败需要返还账户
                BigDecimal amount = payout.getAmount();
                logs.error("ApiCallbackBusiness wechatTransferCallback failed payCode:{}", payCode);
                PayoutDO update = new PayoutDO();
                update.setPayoutId(payout.getPayoutId());
                update.setApplyStatus(PayoutStatusEnum.FAILURE.getCode());
                update.setAuditRemark(res.getFailReason());
                payoutService.updatePayout(update);
                balanceBusiness.modifyBalance(new BalanceEventDTO(payout.getUserType(), payout.getAccountId(), amount,
                        payoutCode, BalanceEventTypeEnum.FAILED_TRANSFER.name()), BalanceEventEnum.R_ADD_F_DEDUCT);
                SystemUtil.getDecrementKey(OrderDataCodeGenerate.generateTransfer(payout.getPayoutAccount()), 1, TimeUnit.DAYS);
            }
        }
    }

    /**
     * @param applyName 申请人过滤条件
     * @Title searchApplicantName
     * @Desc 申请人姓名匹配搜索
     * @Date 2024-09-07 11:02:11.778
     */
    public List<String> searchApplicantName(String applyName) {
        PayoutFieldDTO param = new PayoutFieldDTO();
        param.setCreateName(applyName);
        param.setSearchFiled("p.create_name");
        List<String> list = payoutService.searchTableField(param);
        return BeanUtils.isNotNull(list) ? list : Collections.emptyList();
    }

    /**
     * @param applyPhone 申请人手机号
     * @Title searchApplicantPhone
     * @Desc 申请人手机号匹配搜索
     * @Date 2024-09-07 11:07:02.144
     */
    public List<String> searchApplicantPhone(String applyPhone) {
        PayoutFieldDTO param = new PayoutFieldDTO();
        param.setPhone(applyPhone);
        param.setSearchFiled("p.phone");
        List<String> list = payoutService.searchTableField(param);
        return BeanUtils.isNotNull(list) ? list : Collections.emptyList();
    }

    public Map<String, String> createWechatPayout(PayoutCreateDTO dto) {
        LoginInfo info = SystemContext.getUser();
        ServiceException.throwException(BeanUtils.isNull(info.getBelongId()), "当前用户缺少账户信息");
        BalanceAmountDTO balance = balanceBusiness.getByAccountId((info.getAccountId()));
        BigDecimal payoutAmount = dto.getTransferAmount();
        BigDecimal remainAmount = balance.getRemainAmount();
        ServiceException.throwException(payoutAmount.compareTo(remainAmount) > 0, "提现金额超过账户余额");
        PayoutDO payout = PayoutBuilder.builder().buildPayout(dto).buildUserInfo(info).build();
        payout.setApplyStatus(PayoutStatusEnum.DEPOSIT.getCode());
        payout.setAuditTime(TimeUtils.getNowDate());
        ApiResponseDTO responseDTO = ApiInterfaceFactory.getPaymentsStrategy(PayMode.WECHAT.getCode()).transfer(TransferBO.builder()
                .transferNums(1).transferNO(payout.getPayoutCode()).transferAmount(payout.getAmount())
                .payeeSign(payout.getPayoutAccount()).transferRemark("转账").build());
        if (responseDTO.isSuccess()) {
            balanceBusiness.modifyBalance(new BalanceEventDTO(balance.getAccountType(), balance.getAccountId(), payoutAmount,
                    payout.getPayoutCode(), BalanceEventTypeEnum.CREATE_TRANSFER.name()), BalanceEventEnum.R_DEDUCT_F_ADD);
            payoutService.createPayout(payout);
        } else
            throw new ServiceException("提现失败");
        redissonQueue.setTransferQueue(payout.getPayoutId());
        HashMap<String, String> map = new HashMap<>();
        map.put("mchId", PayCode.MCH_ID);
        map.put("appId", wechatPayConfig.staffAppid);
        map.put("package", responseDTO.getPackageInfo());
        return map;
    }

    public Object getPayoutInfo(String payoutCode, Integer payMode) {
        return ApiInterfaceFactory.getOperateStrategy(payMode).transferInfo(payoutCode);
    }
}

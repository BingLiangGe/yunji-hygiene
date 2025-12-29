package com.yunji.order.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yunji.common.annotation.DataScope;
import com.yunji.common.base.BaseDaoImpl;
import com.yunji.common.enums.business.TradeTypes;
import com.yunji.order.bo.GetOrderTradeBO;
import com.yunji.order.dao.ITradeDao;
import com.yunji.order.domain.TradeDO;
import com.yunji.order.dto.TradeParam;
import com.yunji.order.mapper.ITradeMapper;
import com.yunji.order.vo.TradeBasicVO;
import com.yunji.order.vo.TradeVO;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/16 15:29
 * @description : TODO
 **/
@Repository
public class TradeDaoImpl extends BaseDaoImpl<ITradeMapper, TradeDO> implements ITradeDao {


    @Override
    public TradeDO getTrade(GetOrderTradeBO bo) {
        return lambdaQuery().eq(TradeDO::getTransactionNo, bo.getTransactionNo()).eq(TradeDO::getTradeType, bo.getTradeType()).one();
    }

    @Override
    public boolean existsTrade(GetOrderTradeBO bo) {
        return lambdaQuery().eq(TradeDO::getTransactionNo, bo.getTransactionNo()).eq(TradeDO::getTradeType, bo.getTradeType()).exists();
    }

    @Override
    public TradeDO getByTradeCode(String tradeCode) {
        return lambdaQuery().eq(TradeDO::getTransactionNo, tradeCode).one();
    }

    @Override
    public List<TradeDO> listByTranNo(String transactionNo) {
        return lambdaQuery().eq(TradeDO::getTransactionNo, transactionNo).list();
    }

    @DataScope
    @Override
    public List<TradeDO> tradeList(TradeParam param) {
        LambdaQueryWrapper<TradeDO> query = new LambdaQueryWrapper<>();
        if (param.getCreateTimeE() != null)
            param.setCreateTimeE(param.getCreateTimeE().plusDays(1L));
        query.in(!CollectionUtils.isEmpty(param.getAccountTypeList()), TradeDO::getAccountType, param.getAccountTypeList())
                .in(!CollectionUtils.isEmpty(param.getTradeModeList()), TradeDO::getTradeMode, param.getTradeModeList())
                .in(!CollectionUtils.isEmpty(param.getPayModeList()), TradeDO::getPayMode, param.getPayModeList())
                 //账户模糊查询
                .like(StringUtils.hasLength(param.getAccountName()), TradeDO::getAccountName, param.getAccountName())
                .like(StringUtils.hasLength(param.getAccountTel()), TradeDO::getAccountTel, param.getAccountTel())
                .eq(StringUtils.hasLength(param.getApiCode()), TradeDO::getApiCode, param.getApiCode())
                .like(StringUtils.hasLength(param.getTransactionNo()), TradeDO::getTransactionNo, param.getTransactionNo())
                .eq(param.getCurrentUserId() != null, TradeDO::getUserId, param.getCurrentUserId())
                .eq(param.getPayType() != null, TradeDO::getPayType, param.getPayType())
                .eq(param.getAccountId() != null, TradeDO::getAccountId, param.getAccountId())
                .ge(param.getCreateTimeS() != null, TradeDO::getCreateTime, param.getCreateTimeS())
                .le(param.getCreateTimeE() != null, TradeDO::getCreateTime, param.getCreateTimeE())
                .orderByDesc(TradeDO::getCreateTime);
        if (param.isExport())
            return list(query);
        return pageList(param, query);
    }

    @Override
    public boolean unFrozenByOCode(String orderCode) {
        return lambdaUpdate().eq(TradeDO::getOrderCode, orderCode).notIn(TradeDO::getTradeType, TradeTypes.getSystemTypes())
                .set(TradeDO::getFrozen, 1).update();
    }

    @Override
    public List<String> getAccountName() {
        return baseMapper.getAccountName();
    }

    @Override
    public List<TradeBasicVO> getAccountNameList() {
        return baseMapper.getAccountNameList();
    }

}

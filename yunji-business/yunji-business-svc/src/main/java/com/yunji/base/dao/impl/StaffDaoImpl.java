package com.yunji.base.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.yunji.base.bo.ChangeBindBO;
import com.yunji.base.bo.StaffAccountModifyBO;
import com.yunji.base.dao.IStaffDao;
import com.yunji.common.annotation.DataScope;
import com.yunji.common.base.BaseDaoImpl;
import com.yunji.common.base.Triple;
import com.yunji.common.event.entity.BalanceAmountDTO;
import com.yunji.common.framework.MybatisPlusHelper;
import com.yunji.common.model.domain.StaffDO;
import com.yunji.common.model.dto.StaffFiledDTO;
import com.yunji.common.utils.OrderUtil;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.order.dto.BalancePageDTO;
import com.yunji.system.mapper.IStaffMapper;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : peter-zhu
 * @date : 2024/12/13 15:02
 * @description : TODO
 **/
@Repository
public class StaffDaoImpl extends BaseDaoImpl<IStaffMapper, StaffDO> implements IStaffDao {
    @Override
    public List<String> searchTableField(StaffFiledDTO param) {
        return this.baseMapper.searchTableField(param);
    }

    @Override
    public boolean changeAgent(ChangeBindBO bo) {
        return lambdaUpdate()
                .set(StaffDO::getBelongId, bo.getBelongId())
                .set(StaffDO::getAgentId, bo.getAgentId())
                .set(StaffDO::getAgentName, bo.getAgentName())
                .eq(StaffDO::getManagerId, bo.getSiteId()).update();
    }

    @Override
    public List<StaffDO> listByManagerId(Long managerId) {
        return lambdaQuery().eq(StaffDO::getManagerId, managerId).list();
    }

    @Override
    public List<StaffDO> listByAgentId(Long agentId) {
        return lambdaQuery().eq(StaffDO::getAgentId, agentId).list();
    }

    @Override
    public List<StaffDO> listByBelongId(Long belongId) {
        return lambdaQuery().eq(StaffDO::getBelongId, belongId).list();
    }


    //    UPDATE staff
//        <trim prefix="SET" suffixOverrides=",">
//            <if test="earnAmount != null"> 		earn_amount 	= 	earn_amount + #{earnAmount}, 		</if>
//            <if test="cashAmount != null"> 		cash_amount 	= 	cash_amount + #{cashAmount}, 		</if>
//            <if test="remainAmount != null"> 	remain_amount 	= 	remain_amount + #{remainAmount}, 	</if>
//            <if test="frozenAmount != null"> 	frozen_amount 	= 	frozen_amount + #{frozenAmount}, 	</if>
//            <if test="refundAmount != null"> 	refund_amount 	= 	refund_amount + #{refundAmount}, 	</if>
//            <if test="openid != null"> 			openid 			= 	#{openid}, 							</if>
//            <if test="unionid != null"> 		unionid 		= 	#{unionid}, 						</if>
//        </trim>
//    WHERE del_flag = 0 AND id =#{id}
    @Override
    public boolean updateStaffAccount(StaffAccountModifyBO build) {
        LambdaUpdateChainWrapper<StaffDO> c = lambdaUpdate();
        return c.setSql(BeanUtils.isNotNull(build.getEarnAmount()), MybatisPlusHelper.columnAddCount(StaffDO::getEarnAmount, build.getEarnAmount()))
                .setSql(BeanUtils.isNotNull(build.getCashAmount()), MybatisPlusHelper.columnAddCount(StaffDO::getCashAmount, build.getCashAmount()))
                .setSql(BeanUtils.isNotNull(build.getRemainAmount()), MybatisPlusHelper.columnAddCount(StaffDO::getRemainAmount, build.getRemainAmount()))
                .setSql(BeanUtils.isNotNull(build.getFrozenAmount()), MybatisPlusHelper.columnAddCount(StaffDO::getFrozenAmount, build.getFrozenAmount()))
                .setSql(BeanUtils.isNotNull(build.getRefundAmount()), MybatisPlusHelper.columnAddCount(StaffDO::getRefundAmount, build.getRefundAmount()))
                .eq(StaffDO::getId, build.getId()).update();
    }

    @Override
    public StaffDO getByPhone(String phone) {
        return lambdaQuery().eq(StaffDO::getStaffId, phone).one();
    }

    @Override
    public boolean existsPhone(Long excludeId, String phone) {
        return lambdaQuery().ne(excludeId != null, StaffDO::getId, excludeId).eq(StaffDO::getStaffId, phone).exists();
    }

    @DataScope
    @Override
    public List<StaffDO> scopeList() {
        return lambdaQuery().list();
    }

    @Override
    public boolean updateAccount(BalanceAmountDTO amt) {
        return lambdaUpdate()
                .setSql(BeanUtils.isNotNull(amt.getEarnAmount()), MybatisPlusHelper.columnAddCount(StaffDO::getEarnAmount, amt.getEarnAmount()))
                .setSql(BeanUtils.isNotNull(amt.getCashAmount()), MybatisPlusHelper.columnAddCount(StaffDO::getCashAmount, amt.getCashAmount()))
                .setSql(BeanUtils.isNotNull(amt.getRemainAmount()), MybatisPlusHelper.columnAddCount(StaffDO::getRemainAmount, amt.getRemainAmount()))
                .setSql(BeanUtils.isNotNull(amt.getFrozenAmount()), MybatisPlusHelper.columnAddCount(StaffDO::getFrozenAmount, amt.getFrozenAmount()))
                .setSql(BeanUtils.isNotNull(amt.getRefundAmount()), MybatisPlusHelper.columnAddCount(StaffDO::getRefundAmount, amt.getRefundAmount()))
                .eq(StaffDO::getId, amt.getAccountId()).update();
    }

    @Override
    public BalanceAmountDTO getAccount(Long accountId) {
        return baseMapper.getAccount(accountId);
    }

    @Override
    public List<Triple<Long, Long, BigDecimal>> listStaffExceed(Long staffId) {
        return baseMapper.listStaffExceed(staffId);
    }

//    @DataScope
//    @Override
//    public List<StaffDO> staffPage(BalancePageDTO dto) {
//        LambdaQueryWrapper<StaffDO> query = new LambdaQueryWrapper<>();
//        query.like(StringUtils.hasText(dto.getAccountName()), StaffDO::getStaffName, dto.getAccountName())
//                .like(StringUtils.hasText(dto.getPhoneNumber()), StaffDO::getStaffTel, dto.getPhoneNumber());
//        return pageList(dto, query);
//    }

    @DataScope
    @Override
    public List<StaffDO> staffPage(BalancePageDTO dto) {
        LambdaQueryWrapper<StaffDO> query = new LambdaQueryWrapper<>();

        query.like(StringUtils.hasText(dto.getAccountName()), StaffDO::getStaffName, dto.getAccountName())
                .like(StringUtils.hasText(dto.getPhoneNumber()), StaffDO::getStaffTel, dto.getPhoneNumber());
        // ========= 动态排序：0=正序 1=倒序 =========

        // 分润比例
        if (OrderUtil.hasOrder(dto.getScaleRatioOrder())) {
            if (OrderUtil.isAsc(dto.getScaleRatioOrder())) {
                query.orderByAsc(StaffDO::getScaleRatio);     // 前提：StaffDO 有 getScaleRatio 映射到表字段
            } else {
                query.orderByDesc(StaffDO::getScaleRatio);
            }
        }
        // 钱包余额
        if (OrderUtil.hasOrder(dto.getRemainAmountOrder())) {
            if (OrderUtil.isAsc(dto.getRemainAmountOrder())) {
                query.orderByAsc(StaffDO::getRemainAmount);
            } else {
                query.orderByDesc(StaffDO::getRemainAmount);
            }
        }
        // 冻结金额
        if (OrderUtil.hasOrder(dto.getFrozenAmountOrder())) {
            if (OrderUtil.isAsc(dto.getFrozenAmountOrder())) {
                query.orderByAsc(StaffDO::getFrozenAmount);
            } else {
                query.orderByDesc(StaffDO::getFrozenAmount);
            }
        }
        // 已提现金额
        if (OrderUtil.hasOrder(dto.getCashAmountOrder())) {
            if (OrderUtil.isAsc(dto.getCashAmountOrder())) {
                query.orderByAsc(StaffDO::getCashAmount);
            } else {
                query.orderByDesc(StaffDO::getCashAmount);
            }
        }
        // 累计收益
        if (OrderUtil.hasOrder(dto.getEarnAmountOrder())) {
            if (OrderUtil.isAsc(dto.getEarnAmountOrder())) {
                query.orderByAsc(StaffDO::getEarnAmount);
            } else {
                query.orderByDesc(StaffDO::getEarnAmount);
            }
        }
        // 兜底排序：保证分页稳定
        query.orderByDesc(StaffDO::getStaffId);

        return pageList(dto, query);
    }





    @Override
    public List<Long> listUnDeployStaffIdByLid(Long locationId) {
        return baseMapper.listUnDeployStaffIdByLid(locationId);
    }
}

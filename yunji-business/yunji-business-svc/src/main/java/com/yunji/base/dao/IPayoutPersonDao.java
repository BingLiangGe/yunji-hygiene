package com.yunji.base.dao;

import com.yunji.base.domain.PayoutPersonDO;
import com.yunji.common.base.IBaseDao;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/12 09:43
 * @description : TODO
 **/
public interface IPayoutPersonDao extends IBaseDao<PayoutPersonDO> {
    List<PayoutPersonDO> listByBelongId(Long belongId);

    PayoutPersonDO getByPayMode(Long belongId, Integer payMode);
}
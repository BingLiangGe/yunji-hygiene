package com.yunji.cabinet.dao.impl;

import com.yunji.cabinet.dao.IScanOrderDao;
import com.yunji.cabinet.domain.ScanOrderDO;
import com.yunji.cabinet.mapper.IScanOrderMapper;
import com.yunji.common.base.BaseDaoImpl;
import org.springframework.stereotype.Repository;

/**
 * @author : peter-zhu
 * @date : 2025/6/21 11:22
 * @description : TODO
 **/
@Repository
public class ScanOrderDaoImpl extends BaseDaoImpl<IScanOrderMapper, ScanOrderDO> implements IScanOrderDao {
    @Override
    public boolean offlineScanMsg(String scanCode) {
        return lambdaUpdate().set(ScanOrderDO::getOnlineStatus, 0).eq(ScanOrderDO::getScanCode, scanCode).update();
    }
}

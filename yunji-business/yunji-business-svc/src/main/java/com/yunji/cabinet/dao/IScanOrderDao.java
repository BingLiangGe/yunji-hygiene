package com.yunji.cabinet.dao;

import com.yunji.cabinet.domain.ScanOrderDO;
import com.yunji.common.base.IBaseDao;

/**
 * @author : peter-zhu
 * @date : 2025/6/21 11:17
 * @description : TODO
 **/
public interface IScanOrderDao extends IBaseDao<ScanOrderDO> {
    boolean offlineScanMsg(String scanCode);
}

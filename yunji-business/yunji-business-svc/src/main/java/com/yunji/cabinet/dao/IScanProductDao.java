package com.yunji.cabinet.dao;

import com.yunji.cabinet.domain.ScanProductDO;
import com.yunji.common.base.IBaseDao;

/**
 * @author : peter-zhu
 * @date : 2025/6/21 11:17
 * @description : TODO
 **/
public interface IScanProductDao extends IBaseDao<ScanProductDO> {
    ScanProductDO getUniqueOne(String scanCode, Long containerId, String imei, Long productId);
}

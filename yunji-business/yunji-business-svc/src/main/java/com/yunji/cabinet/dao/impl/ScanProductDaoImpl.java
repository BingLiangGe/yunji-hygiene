package com.yunji.cabinet.dao.impl;

import com.yunji.cabinet.dao.IScanProductDao;
import com.yunji.cabinet.domain.ScanProductDO;
import com.yunji.cabinet.mapper.IScanProductMapper;
import com.yunji.common.base.BaseDaoImpl;
import org.springframework.stereotype.Repository;

/**
 * @author : peter-zhu
 * @date : 2025/6/21 11:24
 * @description : TODO
 **/
@Repository
public class ScanProductDaoImpl extends BaseDaoImpl<IScanProductMapper, ScanProductDO> implements IScanProductDao {
    @Override
    public ScanProductDO getUniqueOne(String scanCode, Long containerId, String imei, Long productId) {
        return lambdaQuery().eq(ScanProductDO::getScanCode, scanCode)
                .eq(ScanProductDO::getContainerId, containerId)
                .eq(ScanProductDO::getImei, imei)
                .eq(ScanProductDO::getProductId, productId)
                .one();
    }
}

package com.yunji.cabinet.service.impl;

import com.yunji.cabinet.cache.CabinetCache;
import com.yunji.cabinet.dao.ICabinetDao;
import com.yunji.cabinet.dao.ITakeDeliveryDao;
import com.yunji.cabinet.dao.ITakeDeliveryInfoDao;
import com.yunji.cabinet.domain.ContainerDO;
import com.yunji.cabinet.domain.TakeDeliveryDO;
import com.yunji.cabinet.domain.TakeDeliveryInfoDO;
import com.yunji.cabinet.params.RecordParam;
import com.yunji.cabinet.service.ITakeDeliveryService;
import com.yunji.cabinet.vo.TakeDeliveryVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service
public class TakeDeliveryServiceImpl implements ITakeDeliveryService {

    @Resource
    ITakeDeliveryDao takeDeliveryDao;

    @Resource
    ITakeDeliveryInfoDao takeDeliveryInfoDao;

    @Resource
    ICabinetDao cabinetDao;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(TakeDeliveryDO takeDeliveryDO, List<TakeDeliveryInfoDO> infoList) {
        takeDeliveryDao.save(takeDeliveryDO);
        infoList.forEach(infoDO -> {
            infoDO.setTakeId(takeDeliveryDO.getTakeId());
            infoDO.setTakeCode(takeDeliveryDO.getTakeCode());
        });
        takeDeliveryInfoDao.saveBatch(infoList);
    }

    @Override
    public List<TakeDeliveryVO> searchPageList(RecordParam param) {
        List<TakeDeliveryVO> voList = takeDeliveryDao.searchPageList(param);
        voList.forEach(vo -> {
            ContainerDO containerDO = cabinetDao.getByImei(vo.getChipImei());
            if (containerDO != null) {
                vo.setContainerName(CabinetCache.getCabinetName(vo.getChipImei()));
            }
        });
        return voList;
    }
}

package com.yunji.cabinet.service.impl;

import com.yunji.cabinet.dao.ICabinetDao;
import com.yunji.cabinet.dao.IMaintainDao;
import com.yunji.cabinet.domain.MaintainDO;
import com.yunji.cabinet.params.RecordParam;
import com.yunji.cabinet.vo.MaintainVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.cabinet.service.impl
 * @Title: MaintainService
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-11-01 15:00:17      V1.0        HuaAo       新建类
 */
@Service
@Slf4j
public class MaintainService {

    @Resource
    IMaintainDao maintainDao;

    @Resource
    ICabinetDao cabinetDao;

    public MaintainDO select(MaintainDO maintain) {
        return maintainDao.select(maintain);
    }

    public boolean create(MaintainDO create) {
        return maintainDao.save(create);
    }

    public boolean update(MaintainDO maintain) {
        return maintainDao.updateById(maintain);
    }

    public List<MaintainVO> searchPageList(RecordParam param) {
        return maintainDao.searchPageList(param);
    }

    public String getImeiByMaintainCode(String maintainCode) {
        return maintainDao.getImeiByMaintainCode(maintainCode);
    }
}
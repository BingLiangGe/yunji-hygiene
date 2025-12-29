package com.yunji.base.dao;

import com.yunji.base.bo.StaffLocationRemoveBO;
import com.yunji.base.domain.StaffLocationDO;
import com.yunji.common.base.IBaseDao;

import java.util.List;

public interface IStaffLocationDao extends IBaseDao<StaffLocationDO> {
    boolean existsLocation(List<Long> list);

    void delete(StaffLocationRemoveBO bo);

    List<Long> listStaffIdByLid(Long locationId);
}

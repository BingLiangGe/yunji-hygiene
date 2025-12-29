package com.yunji.cabinet.dao;

import com.yunji.cabinet.domain.ContainerLimitDO;
import com.yunji.cabinet.params.ContainerLimitParam;
import com.yunji.common.base.IBaseDao;

import java.util.List;

public interface IContainerLimitDao extends IBaseDao<ContainerLimitDO> {
    List<ContainerLimitDO> searchList(ContainerLimitParam param);

    void deleteByProductIds(List<Long> productId);

    Integer getQuantity(Long productId, String containerType);

    List<ContainerLimitDO> selectByProductId(Long id);
}

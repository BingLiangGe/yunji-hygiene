package com.yunji.cabinet.service.impl;

import com.yunji.cabinet.context.convert.ContainerLimitConvert;
import com.yunji.cabinet.dao.IContainerLimitDao;
import com.yunji.cabinet.domain.ContainerLimitDO;
import com.yunji.cabinet.params.ContainerLimitParam;
import com.yunji.cabinet.vo.ContainerLimitVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class ContainerLimitService {

    @Resource
    private IContainerLimitDao containerLimitDao;

    public List<ContainerLimitVO> search(ContainerLimitParam param) {
        return ContainerLimitConvert.DOToVOList(containerLimitDao.searchList(param));
    }

    public ContainerLimitVO select(Long id) {
        return ContainerLimitConvert.DOToVO(containerLimitDao.getById(id));
    }

    public void saveBatch(List<ContainerLimitDO> containerLimitDOS) {
        containerLimitDao.saveBatch(containerLimitDOS);
    }

    public void deleteByProductIds(List<Long> productId) {
        containerLimitDao.deleteByProductIds(productId);
    }

    public Integer getQuantity(Long productId, String containerType) {
        return containerLimitDao.getQuantity(productId, containerType);
    }

    public List<ContainerLimitDO> selectByProductId(Long id) {
        return containerLimitDao.selectByProductId(id);
    }
}

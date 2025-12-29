package com.yunji.cabinet.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yunji.cabinet.dao.IContainerLimitDao;
import com.yunji.cabinet.domain.ContainerLimitDO;
import com.yunji.cabinet.mapper.IContainerLimitMapper;
import com.yunji.cabinet.params.ContainerLimitParam;
import com.yunji.common.base.BaseDaoImpl;
import com.yunji.common.utils.bean.BeanUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ContainerLimitDaoImpl extends BaseDaoImpl<IContainerLimitMapper, ContainerLimitDO> implements IContainerLimitDao {
    @Override
    public List<ContainerLimitDO> searchList(ContainerLimitParam param) {
        return pageList(param, new LambdaQueryWrapper<ContainerLimitDO>()
                .eq(BeanUtils.isNotNull(param.getTypeCode()), ContainerLimitDO::getTypeCode, param.getTypeCode())
                .eq(BeanUtils.isNotNull(param.getProductId()), ContainerLimitDO::getProductId, param.getProductId()));
    }

    @Override
    public void deleteByProductIds(List<Long> productId) {
        lambdaUpdate().in(ContainerLimitDO::getProductId, productId).remove();
    }

    @Override
    public Integer getQuantity(Long productId, String containerType) {
        ContainerLimitDO product = getOne(
                new LambdaQueryWrapper<ContainerLimitDO>()
                        .select(ContainerLimitDO::getCeilingQuantity)
                        .eq(ContainerLimitDO::getProductId, productId)
                        .eq(ContainerLimitDO::getTypeCode, containerType)
        );
        return product != null ? product.getCeilingQuantity() : 0;
    }

    @Override
    public List<ContainerLimitDO> selectByProductId(Long id) {
        return lambdaQuery().eq(ContainerLimitDO::getProductId, id).list();
    }
}

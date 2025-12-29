package com.yunji.cabinet.context.convert;

import com.yunji.cabinet.domain.ContainerLimitDO;
import com.yunji.cabinet.dto.ContainerLimitDTO;
import com.yunji.cabinet.vo.ContainerLimitVO;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.product.cache.ProductCache;

import java.util.ArrayList;
import java.util.List;

public class ContainerLimitConvert {

    public static List<ContainerLimitVO> DOToVOList(List<ContainerLimitDO> doList) {
        List<ContainerLimitVO> voList = new ArrayList<ContainerLimitVO>();
        doList.forEach(d -> {
            voList.add(DOToVO(d));
        });
        return voList;
    }

    public static ContainerLimitVO DOToVO(ContainerLimitDO containerBottom) {
        ContainerLimitVO vo = new ContainerLimitVO();
        BeanUtils.clone(containerBottom, vo);
        vo.setProductName(ProductCache.getProductName(containerBottom.getProductId()));
        return vo;
    }

    public static List<ContainerLimitDO> DTOToDOList(Long productId, List<ContainerLimitDTO> doList) {
        List<ContainerLimitDO> voList = new ArrayList<>();
        doList.forEach(d -> {
            voList.add(DTOToDO(productId, d));
        });
        return voList;
    }

    public static ContainerLimitDO DTOToDO(Long productId, ContainerLimitDTO dto) {
        ContainerLimitDO domain = new ContainerLimitDO();
        BeanUtils.clone(dto, domain);
        domain.setProductId(productId);
        return domain;
    }

    public static List<ContainerLimitDTO> DOToDTOList(List<ContainerLimitDO> limitDOList) {
        List<ContainerLimitDTO> voList = new ArrayList<>();
        limitDOList.forEach(d -> {
            voList.add(DOToDTO(d));
        });
        return voList;
    }

    public static ContainerLimitDTO DOToDTO(ContainerLimitDO param) {
        ContainerLimitDTO domain = new ContainerLimitDTO();
        BeanUtils.clone(param, domain);
        return domain;
    }

}
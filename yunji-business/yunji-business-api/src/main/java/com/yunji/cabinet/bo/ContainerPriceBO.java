package com.yunji.cabinet.bo;

import com.yunji.common.model.cache.CabinetCacheDTO;
import lombok.Data;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2025/3/14 13:46
 * @description : TODO
 **/
@Data
public class ContainerPriceBO {
    private CabinetCacheDTO container;
    private List<ContainerCellPriceBO> cellPriceList;
}

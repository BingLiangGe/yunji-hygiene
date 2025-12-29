package com.yunji.cabinet.bo;

import com.yunji.cabinet.domain.ContainerCell;
import com.yunji.common.model.cache.ProductBelongCacheDTO;
import lombok.Data;


/**
 * @author : peter-zhu
 * @date : 2025/3/14 13:44
 * @description : TODO
 **/
@Data
public class ContainerCellPriceBO {
    private ContainerCell cell;
    private ProductBelongCacheDTO productBelong;

    public ContainerCellPriceBO() {
    }

    public ContainerCellPriceBO(ContainerCell cell, ProductBelongCacheDTO productBelong) {
        this.cell = cell;
        this.productBelong = productBelong;
    }
}

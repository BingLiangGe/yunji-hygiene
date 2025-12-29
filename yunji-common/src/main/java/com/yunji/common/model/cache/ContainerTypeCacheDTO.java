package com.yunji.common.model.cache;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author : peter-zhu
 * @date : 2025/3/18 17:19
 * @description : TODO
 **/
@Data
public class ContainerTypeCacheDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("类型code")
    private String typeCode;

    @ApiModelProperty("类型名称")
    private String typeName;

    @ApiModelProperty("类型高度")
    private BigDecimal typeHeight;

    @ApiModelProperty("格子数")
    private Integer nums;
}

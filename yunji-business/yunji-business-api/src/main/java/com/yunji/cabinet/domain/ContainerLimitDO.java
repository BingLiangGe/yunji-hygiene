package com.yunji.cabinet.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@TableName("tr_container_limit")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContainerLimitDO implements Serializable {

    @ApiModelProperty("商品ID")
    private Long productId;
    @ApiModelProperty("货柜类型")
    private String typeCode;
    @ApiModelProperty("容量上限")
    private Integer ceilingQuantity;
}

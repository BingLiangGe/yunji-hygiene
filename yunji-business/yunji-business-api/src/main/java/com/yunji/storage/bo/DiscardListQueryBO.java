package com.yunji.storage.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DiscardListQueryBO {

    @ApiModelProperty("所属单位")
    private Long belongId;

    @ApiModelProperty("报废状态")
    private Integer discardStatus;
}

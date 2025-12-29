package com.yunji.base.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class DeployStaffDTO {

    @NotNull(message = "点位ID不能为空")
    @ApiModelProperty(value = "点位ID", required = true)
    private Long locationId;

    @ApiModelProperty(value = "员工Ids")
    private List<Long> staffIds;
}

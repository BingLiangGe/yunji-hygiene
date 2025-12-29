package com.yunji.base.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DeployStaffVO {

    @ApiModelProperty("员工ID")
    private Long staffId;

    @ApiModelProperty("员工姓名")
    private String staffName;

}

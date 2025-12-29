package com.yunji.cabinet.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author : peter-zhu
 * @date : 2025/1/15 11:33
 * @description : TODO
 */
@ToString
@Data
public class CabinetActivateDTO implements Serializable {
    private static final long serialVersionUID = -2257434018213274190L;
    @NotBlank(message = "二维码Code不能为空")
    @ApiModelProperty("二维码Code")
    private String qrCode;

    @NotNull(message = "货柜类型CODE不能为空")
    @ApiModelProperty("货柜类型CODE")
    private String typeCode;
}
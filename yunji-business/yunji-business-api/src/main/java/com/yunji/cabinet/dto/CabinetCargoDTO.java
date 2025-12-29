package com.yunji.cabinet.dto;

import com.yunji.cabinet.dto.device.CabinetCargoInfoDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class CabinetCargoDTO {

    @ApiModelProperty("货柜qrcode")
    @NotNull
    private String qrcode;

    @ApiModelProperty("补货数据列表")
    @NotNull
    private List<CabinetCargoInfoDTO> dtoList;

    @ApiModelProperty("是否更换电池 0-否 1-是")
    private Integer changeVolt;

    @ApiModelProperty("是否填满")
    private Boolean isFill = false;

    public Boolean isFill() {
        return isFill;
    }
}

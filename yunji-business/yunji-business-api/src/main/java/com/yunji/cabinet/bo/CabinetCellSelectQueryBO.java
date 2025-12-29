package com.yunji.cabinet.bo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CabinetCellSelectQueryBO {

    private Long cabinetId;

    private Integer ordinal;
}

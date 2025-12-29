package com.yunji.cabinet.bo;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class FillCargoSelectBO {

    private Long maintainId;
    private String maintainCode;
    private Integer ordinal;

}

package com.yunji.cabinet.dto;

import lombok.Data;

@Data
public class CabinetFiledDTO {

    private String createName;
    private String searchFiled;
    private Long belongId;
    private Long parentId;
}

package com.yunji.cabinet.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CabinetCellListQueryBO {

    private Long managerId;

    private Long productId;

    private Integer status;

    private Long belongId;

    private Long containerId;

    private Long templateId;

    private Integer[] ordinals;

}

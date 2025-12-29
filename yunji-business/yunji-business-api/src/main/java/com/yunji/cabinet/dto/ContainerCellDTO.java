package com.yunji.cabinet.dto;

import com.yunji.common.model.enums.CellUpdateEnum;
import lombok.Data;

@Data
public class ContainerCellDTO {
    private Integer productNums = 0;
    private Integer ordinal;
    private Long productId;
    private CellUpdateEnum cellUpdate = CellUpdateEnum.MODIFY;

    public ContainerCellDTO() {
    }

    public ContainerCellDTO(Integer ordinal, Integer productNums) {
        this.productNums = productNums;
        this.ordinal = ordinal;
    }

    public ContainerCellDTO(Integer ordinal, CellUpdateEnum cellUpdate) {
        this.cellUpdate = cellUpdate;
        this.ordinal = ordinal;
    }

    public ContainerCellDTO(Integer ordinal, CellUpdateEnum cellUpdate, Long productId) {
        this.cellUpdate = cellUpdate;
        this.ordinal = ordinal;
        this.productId = productId;
    }

    public ContainerCellDTO(Integer ordinal, CellUpdateEnum cellUpdate, Integer productNums) {
        this.cellUpdate = cellUpdate;
        this.ordinal = ordinal;
        this.productNums = productNums;
    }

    public boolean isEmpty() {
        return CellUpdateEnum.EMPTY.equals(cellUpdate);
    }

    public boolean isFill() {
        return CellUpdateEnum.FILL.equals(cellUpdate);
    }
}

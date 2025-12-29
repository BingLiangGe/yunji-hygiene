package com.yunji.storage.bo;

import lombok.Data;

@Data
public class RepairRemoveBO {

    private Long belongId;

    private Integer repairStatus;

    public RepairRemoveBO(Long belongId, Integer repairStatus) {
        this.belongId = belongId;
        this.repairStatus = repairStatus;
    }
}

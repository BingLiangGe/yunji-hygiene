package com.yunji.storage.bo;

import lombok.Data;

@Data
public class RepairSelectQueryBO {

    private Long belongId;

    private Integer repairStatus;

    private String repairCode;

    public RepairSelectQueryBO(String repairCode) {
        this.repairCode = repairCode;
    }

    public RepairSelectQueryBO(Long belongId, Integer repairStatus) {
        this.belongId = belongId;
        this.repairStatus = repairStatus;
    }
}

package com.yunji.base.bo;

import lombok.Data;

/**
 * @author : peter-zhu
 * @date : 2024/12/10 18:00
 * @description : TODO
 **/
@Data
public class AuditDetailQueryBO {
    private Long detailId;
    private Long auditId;
    private Integer status;

    public AuditDetailQueryBO(Long auditId, Integer status) {
        this.auditId = auditId;
        this.status = status;
    }
}

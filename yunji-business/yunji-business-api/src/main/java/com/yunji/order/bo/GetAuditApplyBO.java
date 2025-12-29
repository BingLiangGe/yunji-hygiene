package com.yunji.order.bo;

import lombok.Data;

import java.util.Date;

/**
 * @author : peter-zhu
 * @date : 2024/12/18 19:34
 * @description : TODO
 **/
@Data
public class GetAuditApplyBO {
    private Date time;
    private Integer applyStatus;

    public GetAuditApplyBO(Integer applyStatus, Date time) {
        this.applyStatus = applyStatus;
        this.time = time;
    }
}

package com.yunji.aggregate.model.dto.base;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.params
 * @Title: SiteAuditCountParam
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-20 16:43:44      V1.0        HuaAo       新建类
 */
@Data
public class AuditCountParam {

    @ApiModelProperty("所属ID")
    private Long belongId;

    @ApiModelProperty("审核状态")
    private Integer auditStatus;
}
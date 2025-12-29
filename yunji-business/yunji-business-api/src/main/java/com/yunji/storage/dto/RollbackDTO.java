package com.yunji.storage.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.dto
 * @Title: RollbackDTO
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-22 14:31:04      V1.0        HuaAo       新建类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RollbackDTO {

    @ApiModelProperty("业务类型")
    private Integer businessType;

    @ApiModelProperty("业务单号")
    private String businessCode;

    @ApiModelProperty("业务状态")
    private Integer businessStatus;

}
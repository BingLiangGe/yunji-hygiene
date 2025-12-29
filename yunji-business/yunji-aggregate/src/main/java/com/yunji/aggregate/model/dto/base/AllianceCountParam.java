package com.yunji.aggregate.model.dto.base;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.params
 * @Title: AllianceCountParam
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-06 10:08:48      V1.0        HuaAo       新建类
 */
@Data
public class AllianceCountParam {

    @ApiModelProperty("用户ID")
    private Long memberId;

    @ApiModelProperty("加盟类型 0-固定租金 1-销售分成 2-免费")
    private Integer allianceType;

    @ApiModelProperty("状态 0-待审核 1-已入住 2-已驳回")
    private Integer allianceStatus;
}
package com.yunji.aggregate.model.vo.container;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.cabinet.vo
 * @Title: SpecificCabinetVO
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-06 17:13:18      V1.0        HuaAo       新建类
 */

@Data
public class SpecificCabinetVO {

    @ApiModelProperty("货柜ID")
    private Long containerId;

    @ApiModelProperty("货柜名称")
    private String containerName;

    @ApiModelProperty("在线状态 0-离线 1-在线")
    private Integer onlineStatus;

}
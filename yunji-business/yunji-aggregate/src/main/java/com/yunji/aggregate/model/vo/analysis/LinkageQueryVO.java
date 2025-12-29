package com.yunji.aggregate.model.vo.analysis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.vo
 * @Title: LinkageQueryVO
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-11 10:40:03      V1.0        HuaAo       新建类
 */
@Data
public class LinkageQueryVO {

    @ApiModelProperty("参数ID")
    private Long id;

    @ApiModelProperty("参数名称")
    private String name;
}
package com.yunji.common.model.params;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.params
 * @Title: BelongSearchParam
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-14 14:25:54      V1.0        HuaAo       新建类
 */
@Data
public class BelongSearchParam {

    @ApiModelProperty("所属ID")
    private Long belongId;

    @ApiModelProperty("父级所属ID")
    private Long parentId;

    @ApiModelProperty("所属名称")
    private String belongName;

    @ApiModelProperty("手机号")
    private String phoneNumber;

    @ApiModelProperty("搜索字段")
    private String searchField;
}
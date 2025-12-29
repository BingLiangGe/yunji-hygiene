package com.yunji.base.params;

import com.yunji.common.annotation.Excel;
import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.params
 * @Title: MessageParam
 * @Description: TODO:
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-06-21 11:19:22      V1.0        HuaAo       新建类
 */
@EqualsAndHashCode(callSuper = true)
@Builder
@Data
public class MessageParam extends PageDTO {

    @ApiModelProperty("用户类型")
    @Excel(name = "用户类型", width = 15)
    private String userType;

    @ApiModelProperty("代理ID")
    @Excel(name = "代理ID", width = 15)
    private Long agentId;

    @ApiModelProperty("经理用户ID")
    @Excel(name = "经理用户ID", width = 15)
    private Long managerId;

    @ApiModelProperty("员工ID")
    @Excel(name = "员工ID", width = 15)
    private Long staffId;

    @ApiModelProperty("公告类型")
    @Excel(name = "公告类型", width = 15)
    private String noticeType;

    private List<Long> ids;
}
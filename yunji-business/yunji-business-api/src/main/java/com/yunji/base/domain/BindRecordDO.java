package com.yunji.base.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.annotation.Excel;
import com.yunji.common.base.BaseDelFlagDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.domain
 * @Title: BindRecord
 * @Description: TODO:
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-07-17 11:04:00      V1.0        HuaAo       新建类
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_bind_record")
public class BindRecordDO extends BaseDelFlagDO implements Serializable {

    private static final long serialVersionUID = 2289779824446183327L;

    @ApiModelProperty("主键ID")
    @TableId(type = IdType.AUTO)
    @Excel(name = "主键ID", width = 15)
    private Long recordId;

    @ApiModelProperty("网点ID")
    @Excel(name = "网点ID", width = 15)
    private Long siteId;

    @ApiModelProperty("经理用户给ID")
    @Excel(name = "经理用户ID", width = 15)
    private Long managerId;

    @ApiModelProperty("代理ID")
    @Excel(name = "代理ID", width = 15)
    private Long agentId;

    @ApiModelProperty("旧代理ID")
    @Excel(name = "旧代理ID", width = 15)
    private Long previousAgentId;
}
package com.yunji.base.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.annotation.Excel;
import com.yunji.common.base.BaseDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;


/**
 * @Description: 代理商绑定站点表$
 * @Author: HuaAo
 * @Date: 2024-04-08$
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_agent_site")
public class AgentSiteDO extends BaseDO implements Serializable {
    private static final long serialVersionUID = -7975610939873691097L;

    @ApiModelProperty("主键ID")
    @TableId(type = IdType.AUTO)
    @Excel(name = "主键ID", width = 15)
    private Long id;

    @ApiModelProperty("网点主键ID")
    @Excel(name = "网点主键ID", width = 15)
    private Long siteId;

    @ApiModelProperty("代理主键ID")
    @Excel(name = "代理主键ID", width = 15)
    private Long agentId;
}

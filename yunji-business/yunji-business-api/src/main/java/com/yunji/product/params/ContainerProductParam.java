package com.yunji.product.params;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.product.params
 * @Title: ContainerProductParam
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-19 10:22:46      V1.0        HuaAo       新建类
 */

public class ContainerProductParam {

    @ApiModelProperty("网点ID")
    private Long siteId;

    @ApiModelProperty("代理ID")
    private Long agentId;

    @ApiModelProperty("用户类型")
    private String userType;

    @ApiModelProperty("所属ID")
    private Long belongId;

    @ApiModelProperty("父级所属ID")
    private Long parentId;

    @ApiModelProperty("货柜Ids")
    private Long containerIds;

    public Long getSiteId() {
        return siteId;
    }

    public void setSiteId(Long siteId) {
        this.siteId = siteId;
    }

    public Long getAgentId() {
        return agentId;
    }

    public void setAgentId(Long agentId) {
        this.agentId = agentId;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public Long getBelongId() {
        return belongId;
    }

    public void setBelongId(Long belongId) {
        this.belongId = belongId;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public Long getContainerIds() {
        return containerIds;
    }

    public void setContainerIds(Long containerIds) {
        this.containerIds = containerIds;
    }
}
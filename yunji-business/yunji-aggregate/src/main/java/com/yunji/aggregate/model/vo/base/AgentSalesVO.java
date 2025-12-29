package com.yunji.aggregate.model.vo.base;

import com.yunji.common.model.domain.AgentDO;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.vo
 * @Title: AgentSalesVo
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-09 19:21:11      V1.0        HuaAo       新建类
 */

public class AgentSalesVO extends AgentDO {

    private static final long serialVersionUID = -4432581672120055639L;

    @ApiModelProperty("网点数")
    private Integer siteNums;

    @ApiModelProperty("员工数")
    private Integer staffNums;

    @ApiModelProperty("货柜数")
    private Integer containerNums;

    @ApiModelProperty("成交笔数")
    private Integer orderNums;

    @ApiModelProperty("销售金额")
    private BigDecimal orderAmount;

    public Integer getSiteNums() {
        return siteNums;
    }

    public void setSiteNums(Integer siteNums) {
        this.siteNums = siteNums;
    }

    public Integer getStaffNums() {
        return staffNums;
    }

    public void setStaffNums(Integer staffNums) {
        this.staffNums = staffNums;
    }

    public Integer getContainerNums() {
        return containerNums;
    }

    public void setContainerNums(Integer containerNums) {
        this.containerNums = containerNums;
    }

    public Integer getOrderNums() {
        return orderNums;
    }

    public void setOrderNums(Integer orderNums) {
        this.orderNums = orderNums;
    }

    public BigDecimal getOrderAmount() {
        return orderAmount;
    }

    public void setOrderAmount(BigDecimal orderAmount) {
        this.orderAmount = orderAmount;
    }
}
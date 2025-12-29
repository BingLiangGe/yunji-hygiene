package com.yunji.aggregate.model.vo.base;

import com.yunji.common.model.domain.SiteDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.vo
 * @Title: SiteSalesVO
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-10 15:36:09      V1.0        HuaAo       新建类
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SiteSalesStatisticsVO extends SiteDO {

    private static final long serialVersionUID = 1355914063015595503L;

    @ApiModelProperty("代理名称")
    private String agentName;

    @ApiModelProperty("员工数")
    private Integer staffNums;

    @ApiModelProperty("货柜数")
    private Integer containerNums;

    @ApiModelProperty("成交笔数")
    private Integer orderNums;

    @ApiModelProperty("销售金额")
    private BigDecimal orderAmount;
}
package com.yunji.aggregate.model.vo.base;

import com.yunji.common.model.domain.AgentDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.vo
 * @Title: AgentEarnsVo
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-10 10:27:53      V1.0        HuaAo       新建类
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AgentEarnsVO extends AgentDO {

    private static final long serialVersionUID = 1203719549457071676L;

    @ApiModelProperty("网点数")
    private Integer siteNums;

    @ApiModelProperty("员工数")
    private Integer staffNums;

    @ApiModelProperty("货柜数")
    private Integer containerNums;

    @ApiModelProperty("收益")
    private BigDecimal earnAmount;

    @ApiModelProperty("收款金额")
    private BigDecimal orderAmount;
}
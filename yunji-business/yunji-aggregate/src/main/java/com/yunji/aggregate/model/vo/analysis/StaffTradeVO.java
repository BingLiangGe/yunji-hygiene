package com.yunji.aggregate.model.vo.analysis;

import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.staff.entity.vo
 * @Title: StaffTransationData
 * @Description: :
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-04-16 16:44:00      V1.0        HuaAo       新建类
 */
@Data
public class StaffTradeVO {

    @Excel(name = "总交易额(元)", width = 15)
    @ApiModelProperty("总交易额(元)")
    private BigDecimal totalPrice;

    @Excel(name = "总交易笔数(笔)", width = 15)
    @ApiModelProperty("总交易笔数(笔)")
    private Integer totalCount;

    @Excel(name = "本周交易额(元)", width = 15)
    @ApiModelProperty("本周交易额(元)")
    private BigDecimal weekPrice;

    @Excel(name = "本周交易额 环比上周", width = 15)
    @ApiModelProperty("本周交易额 环比上周")
    private String compareWeekPrice;

    @Excel(name = "本月交易额(元)", width = 15)
    @ApiModelProperty("本月交易额(元)")
    private BigDecimal monthPrice;

    @Excel(name = "本月交易额 环比上周", width = 15)
    @ApiModelProperty("本月交易额 环比上周")
    private String compareMonthPrice;
}
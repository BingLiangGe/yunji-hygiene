package com.yunji.aggregate.model.vo.analysis;

import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.staff.entity.vo
 * @Title: StaffTradeEveryDay
 * @Description: :
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-04-18 10:39:50      V1.0        HuaAo       新建类
 */
@Data
public class StaffTradeEveryDayVO {
    @Excel(name = "天数", width = 15)
    @ApiModelProperty("天数")
    private String dayTime;

    @Excel(name = "交易额", width = 15)
    @ApiModelProperty("交易额")
    private BigDecimal amount;

    @Excel(name = "交易数", width = 15)
    @ApiModelProperty("交易数")
    private Integer quantity;
}
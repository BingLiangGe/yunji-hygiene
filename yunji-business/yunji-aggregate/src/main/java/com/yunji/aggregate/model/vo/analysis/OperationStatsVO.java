package com.yunji.aggregate.model.vo.analysis;

import com.yunji.aggregate.convert.ITimeSeriesFill;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OperationStatsVO extends ScanUserStatsVO implements ITimeSeriesFill {
    @ApiModelProperty("统计时间")
    private String statsTime;
    @ApiModelProperty("新用户数")
    private Integer newUserNum;
    @ApiModelProperty("老用户数")
    private Integer oldUserNum;

    @ApiModelProperty("游客数量")
    private Integer guestUserNum;

    @ApiModelProperty("低活用户（灵活配置返回的）")
    private Integer churnUserNum;
    @ApiModelProperty("下单率")
    private String payRate;
    @ApiModelProperty("下单频次")
    private BigDecimal payFreq;
    @ApiModelProperty("复购率")
    private String repeatPayRate;
    @ApiModelProperty("复购频次")
    private BigDecimal repeatPayFreq;


    @Override
    public String getTimeStr() {
        return statsTime;
    }

    @Override
    public void setTimeStr(String time) {
        setStatsTime(time);
    }

    public String getPayRate() {
        return payRate + "%";
    }

    public String getRepeatPayRate() {
        return repeatPayRate + "%";
    }

}

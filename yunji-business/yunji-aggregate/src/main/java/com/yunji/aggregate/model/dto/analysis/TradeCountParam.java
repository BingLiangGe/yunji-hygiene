package com.yunji.aggregate.model.dto.analysis;

import com.yunji.common.annotation.Excel;
import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : peter-zhu
 * @date : 2025/3/31 16:12
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class TradeCountParam extends PageDTO {
    @ApiModelProperty("代理ID")
    @Excel(name = "代理ID", width = 15)
    private Long agentId;
    @ApiModelProperty("货柜ID")
    @Excel(name = "货柜ID", width = 15)
    private Long[] containerIds;
    @ApiModelProperty("员工ID")
    @Excel(name = "员工ID", width = 15)
    private Long staffId;
    @ApiModelProperty("商品ID")
    @Excel(name = "商品ID", width = 15)
    private Long[] productIds;
    @ApiModelProperty("所属ID")
    private Long belongId;
    @ApiModelProperty("父属Id")
    private Long parentId;

}

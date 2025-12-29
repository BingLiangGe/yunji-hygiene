package com.yunji.aggregate.model.vo.analysis;

import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.staff.entity.vo
 * @Title: StaffContainerData
 * @Description: :
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-04-17 17:17:52      V1.0        HuaAo       新建类
 */
@Data
public class StaffContainerVO {

    @ApiModelProperty("总货柜数量(个)")
    @Excel(name = "总货柜数量(个)", width = 15)
    private Integer totalCount;

    @ApiModelProperty("在线数量")
    @Excel(name = "在线数量", width = 15)
    private Integer onlineCount;

    @ApiModelProperty("离线数量")
    @Excel(name = "离线数量", width = 15)
    private Integer offlineCount;

    @ApiModelProperty("正常电压数量")
    private Integer normalVoltCount;

    @ApiModelProperty("低电数量")
    private Integer lowVoltCount;


}
package com.yunji.aggregate.model.dto.analysis;

import com.google.common.collect.Sets;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.util.CollectionUtils;

import java.util.Set;

@Data
public class MaintenanceStatsParam extends StatisticsCommonParam {

    @ApiModelProperty("代理商ID")
    private Long agentId;
    @ApiModelProperty("网点ID")
    private Long siteId;
    private Long locationId;
    @ApiModelProperty("点位名称")
    private String locationName;
    @ApiModelProperty("员工姓名")
    private String staffName;
    @ApiModelProperty("员工电话")
    private String staffTel;
    @ApiModelProperty("用户类型")
    private Integer userType;
    @ApiModelProperty("操作人")
    private String operateName;
    @ApiModelProperty("操作人手机号")
    private String operateTel;

    @Override
    public Set<String> getOrderFields() {
        if (CollectionUtils.isEmpty(super.getOrderFields())) {
            super.setOrderDesc(true);
            super.setOrderFields(Sets.newHashSet("cargoNums"));
        }
        return super.getOrderFields();
    }
}

package com.yunji.aggregate.model.dto.analysis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class LocationSalesStatsParam extends StatisticsCommonParam {

    @ApiModelProperty("代理商ID")
    private Long agentId;
    @ApiModelProperty("代理商名称")
    private String agentName;
    @ApiModelProperty("网点ID")
    private Long siteId;
    @ApiModelProperty("网点名称")
    private String siteName;
    @ApiModelProperty("点位ID")
    private Long locationId;
    @ApiModelProperty("点位名称")
    private String locationName;
    @ApiModelProperty("点位类型ID")
    private List<Long> locationTypeIds;
    @ApiModelProperty("点位类型名称")
    private String locationTypeName;
    @ApiModelProperty("网点Id集合")
    private List<Long> siteIds;
    // 商品销量排序：0-升序，1-降序
    @ApiModelProperty("商品销量排序：0-升序，1-降序")
    private Integer salesVolumeOrder;  // 0 - asc, 1 - desc
    // 销售金额排序：0-升序，1-降序
    @ApiModelProperty("销售金额排序：0-升序，1-降序")
    private Integer salesAmountOrder;  // 0 - asc, 1 - des


}

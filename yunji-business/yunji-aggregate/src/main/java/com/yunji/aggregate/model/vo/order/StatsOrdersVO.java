package com.yunji.aggregate.model.vo.order;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @version 1.0
 * @Project yunji-hygiene
 * @Package com.yunji.order.vo
 * @FileName CountOrdersVO.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-09-04 16:23:02
 * @Description 订单统计结果
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * HuaAo0803@163.com	2024-09-04 16:23:02		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@Data
public class StatsOrdersVO {
    @ApiModelProperty(value = "产品ID")
    private Long productId;

    @ApiModelProperty(value = "货柜ID")
    private Long cabinetId;

    @ApiModelProperty(value = "代理ID")
    private Long agentId;

    @ApiModelProperty(value = "网点ID")
    private Long siteId;

    @ApiModelProperty(value = "统计计数")
    private Integer nums;
}
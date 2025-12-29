package com.yunji.aggregate.model.dto.order;

import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @version 1.0
 * @Project yunji-hygiene
 * @Package com.yunji.order.vo
 * @FileName StatsOrdersParams.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-09-04 16:20:12
 * @Description 订单统计参数
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * HuaAo0803@163.com	2024-09-04 16:20:12		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@Data
public class StatsOrdersParams extends PageDTO implements Serializable {
    private static final long serialVersionUID = -7721715754400385871L;

    @ApiModelProperty(value = "产品ID")
    private Long productId;

    @ApiModelProperty(value = "货柜ID")
    private Long cabinetId;

    @ApiModelProperty(value = "属组ID")
    private Long belongId;

    @ApiModelProperty(value = "父属ID")
    private Long parentId;

    @ApiModelProperty(value = "用户类型")
    private String userType;

    @ApiModelProperty(value = "代理ID")
    private Long agentId;

    @ApiModelProperty(value = "网点ID")
    private Long siteId;

}
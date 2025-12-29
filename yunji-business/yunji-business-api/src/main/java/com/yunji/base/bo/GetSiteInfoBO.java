package com.yunji.base.bo;

import com.yunji.common.model.domain.BelongDO;
import com.yunji.common.model.domain.SiteDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author : peter-zhu
 * @date : 2024/12/13 10:30
 * @description : TODO
 **/
@Data
public class GetSiteInfoBO {

    @ApiModelProperty("网点表")
    private SiteDO site;

    @ApiModelProperty("所属表")
    private BelongDO belong;

    @ApiModelProperty("代理商ID")
    private Long agentId;

    @ApiModelProperty("代理商名称")
    private String agentName;

    public GetSiteInfoBO(SiteDO site) {
        this.site = site;
    }
}

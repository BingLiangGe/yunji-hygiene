package com.yunji.common.model.params;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/** 批量已读（按 noticeUserId 列表），解决“刷新后红点不同步” */
@Data
public class NoticeReadIdsParam {
    @ApiModelProperty(value = "noticeUserId 集合（NoticeUserDO主键）", required = true)
    @NotEmpty
    private List<Long> ids;
}

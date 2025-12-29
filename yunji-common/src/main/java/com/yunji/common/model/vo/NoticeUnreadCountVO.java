package com.yunji.common.model.vo;

/**
 * @author : peter-zhu
 * @date : 2025/11/28 20:40
 * @description : TODO
 **/

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class NoticeUnreadCountVO {
    @ApiModelProperty("类型")
    private Integer noticeType;

    @ApiModelProperty("未读数量")
    private Long unreadCount;
}

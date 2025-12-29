package com.yunji.common.model.vo;

import com.yunji.common.base.BaseDelFlagDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.message.vo
 * @Title: SuggestVO
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-10-31 09:17:15      V1.0        HuaAo       新建类
 */
@Data
public class SuggestVO extends BaseDelFlagDO {

    @ApiModelProperty("建议ID")
    private Long suggestId;

    @ApiModelProperty("用户昵称")
    private String userName;

    @ApiModelProperty("手机号")
    private String phoneNumber;

    @ApiModelProperty("内容")
    private String content;

    @ApiModelProperty("阅读状态 0-未读 1-已读")
    private Integer readStatus;

}
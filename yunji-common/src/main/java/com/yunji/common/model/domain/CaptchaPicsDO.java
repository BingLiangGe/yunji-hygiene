package com.yunji.common.model.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.base.BaseDelFlagDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.common.doamin
 * @Title: captchaDO
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-11-19 11:13:15      V1.0        HuaAo       新建类
 */
@Data
@TableName("tc_captcha_pics")
public class CaptchaPicsDO extends BaseDelFlagDO {

    @ApiModelProperty("主键id")
    @TableId(type = IdType.AUTO)
    private Long picsId;

    @ApiModelProperty("图片名称")
    @NotNull
    private String picsName;

    @ApiModelProperty("图片路径")
    @NotNull
    private String path;

    @ApiModelProperty("状态 0-启用 1-停用")
    @NotNull
    private Integer status;

}
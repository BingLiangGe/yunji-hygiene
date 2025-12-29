package com.yunji.base.vo;

import com.yunji.base.domain.ShortCutMenuDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.dto
 * @Title: HomeMenuDTO
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-04 20:11:56      V1.0        HuaAo       新建类
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ShortCutVO extends ShortCutMenuDO {
    private static final long serialVersionUID = 8359396712239178064L;

    @ApiModelProperty("菜单名称")
    private String menuName;

    @ApiModelProperty("菜单标识")
    private String menuIcon;

    @ApiModelProperty("菜单路径")
    private String menuPath;
}
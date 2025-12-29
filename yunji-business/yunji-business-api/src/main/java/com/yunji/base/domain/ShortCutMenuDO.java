package com.yunji.base.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.annotation.Excel;
import com.yunji.common.base.BaseDelFlagDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.domain
 * @Title: ShortCutMenu
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-05 09:24:46      V1.0        HuaAo       新建类
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("v3_shortcut_menu")
public class ShortCutMenuDO extends BaseDelFlagDO implements Serializable {

    private static final long serialVersionUID = -2812024381605807601L;

    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    @Excel(name = "主键ID", width = 15)
    private Long shortCutId;

    @ApiModelProperty("所属单位ID")
    @Excel(name = "所属单位ID", width = 15)
    private Long belongId;

    @ApiModelProperty("用户ID")
    @Excel(name = "用户ID", width = 15)
    private Long userId;

    @ApiModelProperty("菜单ID")
    @Excel(name = "菜单ID", width = 15)
    private Long menuId;

    @ApiModelProperty("状态 0-启用 1-停用")
    @Excel(name = "状态 0-启用 1-停用", width = 15)
    private Integer status;
}
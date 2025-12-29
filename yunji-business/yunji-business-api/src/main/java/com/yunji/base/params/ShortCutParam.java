package com.yunji.base.params;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.params
 * @Title: ShortCutParam
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-05 09:52:35      V1.0        HuaAo       新建类
 */

public class ShortCutParam {

    @ApiModelProperty("主键ID")
    private Long shortCutId;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("所属ID")
    private Long belongId;

    @ApiModelProperty("菜单ID")
    private Long menuId;

    @ApiModelProperty("状态 0-停用 1-启用")
    private Integer status;

    public Long getShortCutId() {
        return shortCutId;
    }

    public void setShortCutId(Long shortCutId) {
        this.shortCutId = shortCutId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getBelongId() {
        return belongId;
    }

    public void setBelongId(Long belongId) {
        this.belongId = belongId;
    }

    public Long getMenuId() {
        return menuId;
    }

    public void setMenuId(Long menuId) {
        this.menuId = menuId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
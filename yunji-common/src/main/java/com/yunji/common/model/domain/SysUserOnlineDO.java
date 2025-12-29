package com.yunji.common.model.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 当前在线会话
 *
 * @author yunji
 */
@Data
public class SysUserOnlineDO {
    /**
     * 会话编号
     */
    @ApiModelProperty("会话编号")
    private String tokenId;

    /**
     * 部门名称
     */
    @ApiModelProperty("部门名称")
    private String deptName;

    /**
     * 用户名称
     */
    @ApiModelProperty("用户名称")
    private String userName;

    /**
     * 登录IP地址
     */
    @ApiModelProperty("登录IP地址")
    private String ipaddr;

    /**
     * 登录地址
     */
    @ApiModelProperty("登陆地址")
    private String loginLocation;

    /**
     * 浏览器类型
     */
    @ApiModelProperty("浏览器类型")
    private String browser;

    /**
     * 操作系统
     */
    @ApiModelProperty("操作系统")
    private String os;

    /**
     * 登录时间
     */
    @ApiModelProperty("登陆时间")
    private LocalDateTime loginTime;
}

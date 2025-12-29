package com.yunji.system.service;

import com.yunji.common.model.domain.SysUserOnlineDO;
import com.yunji.common.model.dto.LoginInfo;

/**
 * 在线用户 服务层
 *
 * @author yunji
 */
public interface ISysUserOnlineService {
    /**
     * 通过登录地址查询信息
     *
     * @param ipaddr 登录地址
     * @param user   用户信息
     * @return 在线用户信息
     */
    public SysUserOnlineDO selectOnlineByIpaddr(String ipaddr, LoginInfo user);

    /**
     * 通过用户名称查询信息
     *
     * @param userName 用户名称
     * @param user     用户信息
     * @return 在线用户信息
     */
    public SysUserOnlineDO selectOnlineByUserName(String userName, LoginInfo user);

    /**
     * 通过登录地址/用户名称查询信息
     *
     * @param ipaddr   登录地址
     * @param userName 用户名称
     * @param user     用户信息
     * @return 在线用户信息
     */
    public SysUserOnlineDO selectOnlineByInfo(String ipaddr, String userName, LoginInfo user);

    /**
     * 设置在线用户信息
     *
     * @param user 用户信息
     * @return 在线用户
     */
    public SysUserOnlineDO loginUserToUserOnline(LoginInfo user);
}

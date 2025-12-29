package com.yunji.system.service;

import com.yunji.common.model.domain.SysUserDO;
import com.yunji.common.model.dto.LoginInfo;

import java.util.List;

/**
 * 用户 业务层
 *
 * @author yunji
 */
public interface ISysUserService {
    /**
     * @param user 用户信息
     * @Title selectUserList
     * @Desc 根据条件分页查询用户列表
     * @Date 2024-06-01 15:03:21.752
     * @Return List<SysUser> 用户信息集合信息
     */
    List<SysUserDO> selectUserList(SysUserDO user);

    /**
     * @param user 用户信息
     * @Title selectUserList
     * @Desc 根据条件分页查询用户列表
     * @Date 2024-06-01 15:03:21.752
     * @Return List<SysUser> 用户信息集合信息
     */
    List<SysUserDO> searchUserList(SysUserDO user);

    /**
     * @param user 用户信息
     * @Title selectAllocatedList
     * @Desc 根据条件分页查询已分配用户角色列表
     * @Date 2024-06-01 15:03:37.815
     * @Return List<SysUser> 用户信息集合信息
     */
    List<SysUserDO> selectAllocatedList(SysUserDO user);

    /**
     * @param user 用户信息
     * @Title selectUnallocatedList
     * @Desc 根据条件分页查询未分配用户角色列表
     * @Date 2024-06-01 15:03:51.940
     * @Return List<SysUser> 用户信息集合信息
     */
    List<SysUserDO> selectUnallocatedList(SysUserDO user);

    /**
     * @param userName 用户名
     * @Title selectUserByUserName
     * @Desc 通过用户名查询用户
     * @Date 2024-06-01 15:04:07.189
     * @Return SysUser 用户对象信息
     */
    SysUserDO selectUserByUserName(String userName);

    /**
     * @param userId 用户ID
     * @Title selectUserById
     * @Desc 通过用户ID查询用户
     * @Date 2024-06-01 15:04:20.830
     * @Return SysUser 用户对象信息
     */
    SysUserDO selectUserById(Long userId);

    /**
     * @param userName 用户名
     * @Title selectUserRoleGroup
     * @Desc 根据用户ID查询用户所属角色组
     * @Date 2024-06-01 15:04:35.316
     * @Return String 结果
     */
    String selectUserRoleGroup(String userName);

    /**
     * @param userName 用户名
     * @Title selectUserPostGroup
     * @Desc 根据用户ID查询用户所属岗位组
     * @Date 2024-06-01 15:04:51.803
     * @Return String 结果
     */
    String selectUserPostGroup(String userName);

    /**
     * @param user 用户信息
     * @Title checkUserNameUnique
     * @Desc 校验用户名称是否唯一
     * @Date 2024-06-01 15:05:26.042
     * @Return boolean 结果
     */
    boolean checkUserNameUnique(SysUserDO user);

    /**
     * @param user 用户信息
     * @Title checkPhoneUnique
     * @Desc 校验手机号码是否唯一
     * @Date 2024-06-01 15:05:40.187
     * @Return boolean 结果
     */
    boolean checkPhoneUnique(SysUserDO user);

    /**
     * @param user 用户信息
     * @Title checkEmailUnique
     * @Desc 校验email是否唯一
     * @Date 2024-06-01 15:05:54.301
     * @Return boolean 结果
     */
    boolean checkEmailUnique(SysUserDO user);

    /**
     * @param user 用户信息
     * @Title checkUserAllowed
     * @Desc 校验用户是否允许操作
     * @Date 2024-06-01 15:06:07.835
     */
    void checkUserAllowed(SysUserDO user);

    /**
     * @param userId 用户id
     * @Title checkUserDataScope
     * @Desc 校验用户是否有数据权限
     * @Date 2024-06-01 15:07:47.462
     */
    void checkUserDataScope(Long userId);

    /**
     * @param user 用户信息
     * @Title insertUser
     * @Desc 新增用户信息
     * @Date 2024-06-01 15:07:56.604
     * @Return int 新增记录
     */
    int insertUser(SysUserDO user);

    /**
     * @param user 用户信息
     * @Title registerUser
     * @Desc 注册用户信息
     * @Date 2024-06-01 15:08:14.354
     * @Return boolean 注册结果
     */
    boolean registerUser(SysUserDO user);

    /**
     * @param user 用户信息
     * @Title updateUser
     * @Desc 修改用户信息
     * @Date 2024-06-01 15:08:31.525
     * @Return int 修改记录
     */
    int updateUser(SysUserDO user);

    /**
     * @param userId   用户Id
     * @param belongId 所属ID
     * @Title updateUserBelong
     * @Desc 更新用户所属
     * @Date 2024-08-17 18:25:36.639
     * @Return boolean 更新结果
     */
    boolean updateUserBelong(Long userId, Long belongId);

    /**
     * @return boolean 修改结果
     * @Title updateUserAccount
     * @Desc 修改用户账户信息
     * @Date 2024-04-16 10:49:59
     * @Param user 用户信息
     */
    boolean updateUserAccount(SysUserDO user);

    /**
     * @param userId  用户ID
     * @param roleIds 角色组
     * @Title insertUserAuth
     * @Desc 用户授权角色
     * @Date 2024-06-01 15:08:54.130
     */
    void insertUserAuth(Long userId, Long[] roleIds);

    /**
     * @param user 用户信息
     * @Title updateUserStatus
     * @Desc 修改用户状态
     * @Date 2024-06-01 15:09:08.055
     * @Return int 修改记录
     */
    int updateUserStatus(SysUserDO user);

    int updateUserStatus(Long userId, Integer status);

    /**
     * @param user 用户信息
     * @Title updateUserProfile
     * @Desc 修改用户基本信息
     * @Date 2024-06-01 15:09:27.695
     * @Return int 修改记录
     */
    int updateUserProfile(SysUserDO user);

    /**
     * @param userName 用户名
     * @param avatar   头像地址
     * @Title updateUserAvatar
     * @Desc 修改用户头像
     * @Date 2024-06-01 15:09:41.848
     * @Return boolean 修改结果
     */
    boolean updateUserAvatar(String userName, String avatar);

    /**
     * @param user 用户信息
     * @Title resetPwd
     * @Desc 重置用户密码
     * @Date 2024-06-01 15:10:26.044
     * @Return int 重置记录
     */
    int resetPwd(SysUserDO user);

    /**
     * @param userName 用户名
     * @param password 密码
     * @Title resetUserPwd
     * @Desc 重置用户密码
     * @Date 2024-06-01 15:10:46.677
     * @Return int 重置记录
     */
    int resetUserPwd(String userName, String password);

    /**
     * @param userId 用户ID
     * @Title deleteUserById
     * @Desc 通过用户ID删除用户
     * @Date 2024-06-01 15:11:07.374
     * @Return int 删除记录
     */
    int deleteUserById(Long userId);

    /**
     * @param userIds 用户ID数组
     * @Title deleteUserByIds
     * @Desc 批量删除用户信息
     * @Date 2024-06-01 15:11:28.042
     * @Return int 删除记录
     */
    int deleteUserByIds(Long... userIds);

    /**
     * @param userList 用户数据列表
     * @param support  是否更新支持，如果已存在，则进行更新数据
     * @param username 操作用户
     * @Title importUser
     * @Desc 导入用户数据
     * @Date 2024-06-01 15:11:57.007
     * @Return String 导入结果
     */
    String importUser(List<SysUserDO> userList, Boolean support, String username);

    LoginInfo getLoginInfo(String userName, String userType);

    boolean isMasterStatusDisable(Long belongId);

    Long getParentBelong(Long belongId);

    void updateOpenId(LoginInfo info);

    boolean isExistUser(String phone, String userTYpe);
}

package com.yunji.system.mapper;

import com.yunji.common.annotation.DataScope;
import com.yunji.common.model.domain.SysUserDO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 用户表 数据层
 *
 * @author yunji
 */
public interface SysUserMapper {
    /**
     * 根据条件分页查询用户列表
     *
     * @param sysUser 用户信息
     * @return 用户信息集合信息
     */
    @DataScope
    List<SysUserDO> selectUserList(SysUserDO sysUser);

    /**
     * 根据条件分页查询用户列表
     *
     * @param sysUser 用户信息
     * @return 用户信息集合信息
     */
    List<SysUserDO> searchUserList(SysUserDO sysUser);

    /**
     * 根据条件分页查询已配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    List<SysUserDO> selectAllocatedList(SysUserDO user);

    /**
     * 根据条件分页查询未分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    List<SysUserDO> selectUnallocatedList(SysUserDO user);

    /**
     * 通过用户名查询用户
     *
     * @param userName 用户名
     * @return 用户对象信息
     */
    SysUserDO selectUserByUserName(String userName);


    SysUserDO selectUser(@Param("userName") String userName, @Param("userType") String userType);

    /**
     * 通过用户ID查询用户
     *
     * @param userId 用户ID
     * @return 用户对象信息
     */
    SysUserDO selectUserById(Long userId);

    /**
     * 新增用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    int insertUser(SysUserDO user);

    /**
     * 修改用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    int updateUser(SysUserDO user);

    /**
     * @return int 修改记录
     * @Title updateUserAccount
     * @Desc 修改账户信息
     * @Date 2024-04-16 10:49:35
     * @Param user 用户信息
     */
    int updateUserAccount(SysUserDO user);

    /**
     * 修改用户头像
     *
     * @param userName 用户名
     * @param avatar   头像地址
     * @return 结果
     */
    int updateUserAvatar(@Param("userName") String userName, @Param("avatar") String avatar);

    /**
     * 重置用户密码
     *
     * @param userName 用户名
     * @param password 密码
     * @return 结果
     */
    int resetUserPwd(@Param("userName") String userName, @Param("password") String password);

    /**
     * 通过用户ID删除用户
     *
     * @param userId 用户ID
     * @return 结果
     */
    int deleteUserById(Long userId);

    /**
     * 批量删除用户信息
     *
     * @param userIds 需要删除的用户ID
     * @return 结果
     */
    int deleteUserByIds(Long[] userIds);

    /**
     * 校验用户名称是否唯一
     *
     * @param userName 用户名称
     * @return 结果
     */
    SysUserDO checkUserNameUnique(@Param("userName") String userName, @Param("userType") String userType);

    /**
     * 校验手机号码是否唯一
     *
     * @param phonenumber 手机号码
     * @return 结果
     */
    SysUserDO checkPhoneUnique(String phonenumber);

    /**
     * 校验email是否唯一
     *
     * @param email 用户邮箱
     * @return 结果
     */
    SysUserDO checkEmailUnique(String email);

    //检查代理商账号是否唯一
    int checkUserAgentName(@Param("id") Long agentId, @Param("name") String agentTel);

    //修改代理商账号
    int updateAgentUser(SysUserDO sysUser);

    @Update("update sys_user set openid=#{openid},unionid=#{unionid} where user_id=#{userId}")
    boolean updateOpenId(@Param("userId") Long userId, @Param("openid") String openid, @Param("unionid") String unionid);

    SysUserDO existUser(@Param("userName") String phone, @Param("userType") String userType);

    @Select("select `status` from sys_user where del_flag='0' and belong_id=#{belongId} and main_account=1 limit 1")
    Integer getMasterStatus(Long belongId);
}

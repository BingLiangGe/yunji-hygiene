package com.yunji.system.service.impl;

import com.yunji.common.annotation.RuoYiDataScope;
import com.yunji.common.constant.UserCode;
import com.yunji.common.enums.common.UserType;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.model.domain.*;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.utils.SecurityUtils;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.common.utils.bean.BeanValidators;
import com.yunji.common.utils.spring.SpringUtils;
import com.yunji.system.convert.LoginInfoConvert;
import com.yunji.system.mapper.*;
import com.yunji.system.service.ISysConfigService;
import com.yunji.system.service.ISysUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.validation.Validator;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户 业务层处理
 *
 * @author yunji
 */
@Service
public class SysUserServiceImpl implements ISysUserService {
    private static final Logger log = LoggerFactory.getLogger(SysUserServiceImpl.class);

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    protected IStaffMapper staffMapper;

    @Autowired
    protected IMemberMapper memberMapper;

    @Autowired
    private SysRoleMapper roleMapper;

    @Autowired
    private SysPostMapper postMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private SysUserPostMapper userPostMapper;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    protected Validator validator;

    @Autowired
    private IBelongMapper belongMapper;

    /**
     * 根据条件分页查询用户列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    @RuoYiDataScope(deptAlias = "d", userAlias = "u")
    public List<SysUserDO> selectUserList(SysUserDO user) {
        return userMapper.selectUserList(user);
    }

    /**
     * 根据条件分页查询用户列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    public List<SysUserDO> searchUserList(SysUserDO user) {
        return userMapper.searchUserList(user);
    }

    /**
     * 根据条件分页查询已分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    @RuoYiDataScope(deptAlias = "d", userAlias = "u")
    public List<SysUserDO> selectAllocatedList(SysUserDO user) {
        return userMapper.selectAllocatedList(user);
    }

    /**
     * 根据条件分页查询未分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    @RuoYiDataScope(deptAlias = "d", userAlias = "u")
    public List<SysUserDO> selectUnallocatedList(SysUserDO user) {
        return userMapper.selectUnallocatedList(user);
    }

    /**
     * 通过用户名查询用户
     *
     * @param userName 用户名
     * @return 用户对象信息
     */
    @Override
    public SysUserDO selectUserByUserName(String userName) {
        return userMapper.selectUserByUserName(userName);
    }

    @Override
    public LoginInfo getLoginInfo(String userName, String userType) {
        if (UserType.isStaff(userType))
            return LoginInfoConvert.convertLoginInfo(staffMapper.getStaff(userName));
        else if (UserType.isSysUser(userType))
            return LoginInfoConvert.convertLoginInfo(userMapper.selectUser(userName, userType));
        else if (UserType.isMember(userType))
            return LoginInfoConvert.convertLoginInfo(memberMapper.getByPhone(userName));
        else
            throw new ServiceException("不支持的用户类型");
    }

    @Override
    public boolean isMasterStatusDisable(Long belongId) {
        Integer masterDisable = userMapper.getMasterStatus(belongId);
        return masterDisable == null || masterDisable == 1;
    }

    @Override
    public Long getParentBelong(Long belongId) {
        return belongMapper.getParentBelong(belongId);
    }

    @Override
    public void updateOpenId(LoginInfo info) {
        String userType = info.getUserType();
        if (UserType.isStaff(userType))
            staffMapper.updateOpenId(info.getUserId(), info.getOpenid(), info.getUnionid());
        else if (UserType.isSysUser(userType))
            userMapper.updateOpenId(info.getUserId(), info.getOpenid(), info.getUnionid());
        else if (UserType.isMember(userType))
            memberMapper.updateOpenId(info.getUserId(), info.getOpenid(), info.getUnionid());
        else
            throw new ServiceException("不支持的用户类型");
    }

    @Override
    public boolean isExistUser(String phone, String userTYpe) {
        SysUserDO sysUserDO = userMapper.existUser(phone, userTYpe);
        return sysUserDO != null;
    }

    /**
     * 通过用户ID查询用户
     *
     * @param userId 用户ID
     * @return 用户对象信息
     */
    @Override
    public SysUserDO selectUserById(Long userId) {
        return userMapper.selectUserById(userId);
    }

    /**
     * 查询用户所属角色组
     *
     * @param userName 用户名
     * @return 结果
     */
    @Override
    public String selectUserRoleGroup(String userName) {
        List<SysRoleDO> list = roleMapper.selectRolesByUserName(userName);
        if (CollectionUtils.isEmpty(list)) {
            return "";
        }
        return list.stream().map(SysRoleDO::getRoleName).collect(Collectors.joining(","));
    }

    /**
     * 查询用户所属岗位组
     *
     * @param userName 用户名
     * @return 结果
     */
    @Override
    public String selectUserPostGroup(String userName) {
        List<SysPostDO> list = postMapper.selectPostsByUserName(userName);
        if (CollectionUtils.isEmpty(list)) {
            return "";
        }
        return list.stream().map(SysPostDO::getPostName).collect(Collectors.joining(","));
    }

    /**
     * 校验用户名称是否唯一
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public boolean checkUserNameUnique(SysUserDO user) {
        Long userId = BeanUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        SysUserDO info = userMapper.checkUserNameUnique(user.getUserName(), user.getUserType());
        if (BeanUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue()) {
            return UserCode.NOT_UNIQUE;
        }
        return UserCode.UNIQUE;
    }

    /**
     * 校验手机号码是否唯一
     *
     * @param user 用户信息
     * @return
     */
    @Override
    public boolean checkPhoneUnique(SysUserDO user) {
        Long userId = BeanUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        SysUserDO info = userMapper.checkPhoneUnique(user.getPhonenumber());
        if (BeanUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue()) {
            return UserCode.NOT_UNIQUE;
        }
        return UserCode.UNIQUE;
    }

    /**
     * 校验email是否唯一
     *
     * @param user 用户信息
     * @return
     */
    @Override
    public boolean checkEmailUnique(SysUserDO user) {
        Long userId = BeanUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        SysUserDO info = userMapper.checkEmailUnique(user.getEmail());
        if (BeanUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue()) {
            return UserCode.NOT_UNIQUE;
        }
        return UserCode.UNIQUE;
    }

    /**
     * 校验用户是否允许操作
     *
     * @param user 用户信息
     */
    @Override
    public void checkUserAllowed(SysUserDO user) {
        if (BeanUtils.isNotNull(user.getUserId()) && user.isAdmin()) {
            throw new ServiceException("不允许操作超级管理员用户");
        }
    }

    /**
     * 校验用户是否有数据权限
     *
     * @param userId 用户id
     */
    @Override
    public void checkUserDataScope(Long userId) {
        if (SysUserDO.isAdmin(SecurityUtils.getUserId())) {
            return;
        }
        SysUserDO user = new SysUserDO();
        user.setUserId(userId);
        List<SysUserDO> users = SpringUtils.getAopProxy(this).selectUserList(user);
        if (BeanUtils.isNull(users)) {
            throw new ServiceException("没有权限访问用户数据！");
        }
    }

    /**
     * 新增保存用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    @Transactional
    public int insertUser(SysUserDO user) {
        // 新增用户信息
        int rows = userMapper.insertUser(user);
        // 新增用户岗位关联
        insertUserPost(user);
        // 新增用户与角色管理
        insertUserRole(user);
        return rows;
    }

    /**
     * 注册用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public boolean registerUser(SysUserDO user) {
        return userMapper.insertUser(user) > 0;
    }

    /**
     * 修改保存用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    @Transactional
    public int updateUser(SysUserDO user) {
        Long userId = user.getUserId();
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 新增用户与角色管理
        insertUserRole(user);
        // 删除用户与岗位关联
        userPostMapper.deleteUserPostByUserId(userId);
        // 新增用户与岗位管理
        insertUserPost(user);
        return userMapper.updateUser(user);
    }

    /**
     * @param userId   用户Id
     * @param belongId 所属ID
     * @Title updateUserBelong
     * @Desc 更新用户所属
     * @Date 2024-08-17 18:25:36.639
     * @Return boolean 更新结果
     */
    public boolean updateUserBelong(Long userId, Long belongId) {
        SysUserDO user = new SysUserDO();
        user.setUserId(userId);
        user.setBelongId(belongId);
        return userMapper.updateUser(user) > 0;
    }

    /**
     * @param user 用户信息
     * @Title updateUserAccount
     * @Desc 更新用户账户金额
     * @Date 2024-08-17 18:24:48.529
     * @Return boolean 更新结果
     */
    @Override
    public boolean updateUserAccount(SysUserDO user) {
        return userMapper.updateUserAccount(user) > 0;
    }

    /**
     * 用户授权角色
     *
     * @param userId  用户ID
     * @param roleIds 角色组
     */
    @Override
    @Transactional
    public void insertUserAuth(Long userId, Long[] roleIds) {
        userRoleMapper.deleteUserRoleByUserId(userId);
        insertUserRole(userId, roleIds);
    }

    /**
     * 修改用户状态
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int updateUserStatus(SysUserDO user) {
        return userMapper.updateUser(user);
    }

    @Override
    public int updateUserStatus(Long userId, Integer status) {
        SysUserDO sysUserDO = new SysUserDO();
        sysUserDO.setUserId(userId);
        sysUserDO.setStatus(status);
        return userMapper.updateUser(sysUserDO);
    }

    /**
     * 修改用户基本信息
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int updateUserProfile(SysUserDO user) {
        return userMapper.updateUser(user);
    }

    /**
     * 修改用户头像
     *
     * @param userName 用户名
     * @param avatar   头像地址
     * @return 结果
     */
    @Override
    public boolean updateUserAvatar(String userName, String avatar) {
        return userMapper.updateUserAvatar(userName, avatar) > 0;
    }

    /**
     * 重置用户密码
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int resetPwd(SysUserDO user) {
        return userMapper.updateUser(user);
    }

    /**
     * 重置用户密码
     *
     * @param userName 用户名
     * @param password 密码
     * @return 结果
     */
    @Override
    public int resetUserPwd(String userName, String password) {
        return userMapper.resetUserPwd(userName, password);
    }

    /**
     * 新增用户角色信息
     *
     * @param user 用户对象
     */
    public void insertUserRole(SysUserDO user) {
        this.insertUserRole(user.getUserId(), user.getRoleIds());
    }

    /**
     * 新增用户岗位信息
     *
     * @param user 用户对象
     */
    public void insertUserPost(SysUserDO user) {
        Long[] posts = user.getPostIds();
        if (BeanUtils.isNull(posts)) {
            return;
        }
        // 新增用户与岗位管理
        List<SysUserPostDO> list = new ArrayList<SysUserPostDO>(posts.length);
        for (Long postId : posts) {
            SysUserPostDO up = new SysUserPostDO();
            up.setUserId(user.getUserId());
            up.setPostId(postId);
            list.add(up);
        }
        userPostMapper.batchUserPost(list);
    }

    /**
     * 新增用户角色信息
     *
     * @param userId  用户ID
     * @param roleIds 角色组
     */
    public void insertUserRole(Long userId, Long[] roleIds) {
        if (BeanUtils.isNull(roleIds)) {
            return;
        }

        // 新增用户与角色管理
        List<SysUserRoleDO> list = new ArrayList<SysUserRoleDO>(roleIds.length);
        for (Long roleId : roleIds) {
            SysUserRoleDO ur = new SysUserRoleDO();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            list.add(ur);
        }
        userRoleMapper.batchUserRole(list);
    }

    /**
     * 通过用户ID删除用户
     *
     * @param userId 用户ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteUserById(Long userId) {
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 删除用户与岗位表
        userPostMapper.deleteUserPostByUserId(userId);
        return userMapper.deleteUserById(userId);
    }

    /**
     * 批量删除用户信息
     *
     * @param userIds 需要删除的用户ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteUserByIds(Long... userIds) {
        for (Long userId : userIds) {
            checkUserAllowed(new SysUserDO(userId));
            checkUserDataScope(userId);
        }
        // 删除用户与角色关联
        userRoleMapper.deleteUserRole(userIds);
        // 删除用户与岗位关联
        userPostMapper.deleteUserPost(userIds);
        return userMapper.deleteUserByIds(userIds);
    }

    /**
     * 导入用户数据
     *
     * @param userList        用户数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    @Override
    public String importUser(List<SysUserDO> userList, Boolean isUpdateSupport, String operName) {
        if (BeanUtils.isNull(userList) || userList.size() == 0) {
            throw new ServiceException("导入用户数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        String password = configService.selectConfigByKey("sys.user.initPassword");
        for (SysUserDO user : userList) {
            try {
                // 验证是否存在这个用户
                SysUserDO u = userMapper.selectUserByUserName(user.getUserName());
                if (BeanUtils.isNull(u)) {
                    BeanValidators.validateWithException(validator, user);
                    user.setPassword(SecurityUtils.encryptPassword(password));
                    user.setCreateBy(operName);
                    userMapper.insertUser(user);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、账号 " + user.getUserName() + " 导入成功");
                } else if (isUpdateSupport) {
                    BeanValidators.validateWithException(validator, user);
                    checkUserAllowed(u);
                    checkUserDataScope(u.getUserId());
                    user.setUserId(u.getUserId());
                    user.setUpdateBy(operName);
                    userMapper.updateUser(user);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、账号 " + user.getUserName() + " 更新成功");
                } else {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "、账号 " + user.getUserName() + " 已存在");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、账号 " + user.getUserName() + " 导入失败：";
                failureMsg.append(msg + e.getMessage());
                log.error(msg, e);
            }
        }
        if (failureNum > 0) {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new ServiceException(failureMsg.toString());
        } else {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
        return successMsg.toString();
    }


    /**
     * 检查代理商账户是否唯一
     *
     * @param agentId
     * @param agentTel
     */
    public boolean checkUserAgentName(Long agentId, String agentTel) {
        return userMapper.checkUserAgentName(agentId, agentTel) == 0;
    }

    /**
     * 修改代理商账号
     *
     * @param sysUser
     */
    public int updateAgentUser(SysUserDO sysUser) {
        return userMapper.updateAgentUser(sysUser);
    }
}

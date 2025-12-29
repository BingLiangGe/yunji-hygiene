package com.yunji.system.service.impl;

import com.yunji.common.annotation.RuoYiDataScope;
import com.yunji.common.constant.UserCode;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.model.domain.SysRoleDO;
import com.yunji.common.model.domain.SysRoleDeptDO;
import com.yunji.common.model.domain.SysRoleMenuDO;
import com.yunji.common.model.domain.SysUserRoleDO;
import com.yunji.common.model.vo.RoleVo;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.common.utils.spring.SpringUtils;
import com.yunji.system.context.SystemContext;
import com.yunji.system.mapper.SysRoleDeptMapper;
import com.yunji.system.mapper.SysRoleMapper;
import com.yunji.system.mapper.SysRoleMenuMapper;
import com.yunji.system.mapper.SysUserRoleMapper;
import com.yunji.system.service.ISysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 角色 业务层处理
 *
 * @author yunji
 */
@Service
public class SysRoleServiceImpl implements ISysRoleService {
    @Autowired
    private SysRoleMapper roleMapper;

    @Autowired
    private SysRoleMenuMapper roleMenuMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private SysRoleDeptMapper roleDeptMapper;

    /**
     * 根据条件分页查询角色数据
     *
     * @param role 角色信息
     * @return 角色数据集合信息
     */
    @Override
    @RuoYiDataScope(deptAlias = "d")
    public List<SysRoleDO> selectRoleList(SysRoleDO role) {
        return roleMapper.selectRoleList(role);
    }

    /**
     * 根据条件分页查询角色数据
     *
     * @param role 角色信息
     * @return 角色数据集合信息
     */
    @Override
    public List<SysRoleDO> searchRoleList(SysRoleDO role) {
        return roleMapper.searchRoleList(role);
    }

    /**
     * 根据用户ID查询角色
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    @Override
    public List<SysRoleDO> selectRolesByUserId(Long userId) {
        List<SysRoleDO> userRoles = roleMapper.selectRolePermissionByUserId(userId);
        List<SysRoleDO> roles = selectRoleAll();
        for (SysRoleDO role : roles) {
            for (SysRoleDO userRole : userRoles) {
                if (role.getRoleId().longValue() == userRole.getRoleId().longValue()) {
                    role.setFlag(true);
                    break;
                }
            }
        }
        return roles;
    }

    /**
     * 根据用户ID查询权限
     *
     * @param userId 用户ID
     * @return 权限列表
     */
    @Override
    public Set<String> selectRolePermissionByUserId(Long userId) {
        List<SysRoleDO> perms = roleMapper.selectRolePermissionByUserId(userId);
        Set<String> permsSet = new HashSet<>();
        for (SysRoleDO perm : perms) {
            if (BeanUtils.isNotNull(perm)) {
                permsSet.addAll(Arrays.asList(perm.getRoleKey().trim().split(",")));
            }
        }
        return permsSet;
    }

    /**
     * 查询所有角色
     *
     * @return 角色列表
     */
    @Override
    public List<SysRoleDO> selectRoleAll() {
        return SpringUtils.getAopProxy(this).selectRoleList(new SysRoleDO());
    }

    /**
     * 根据用户ID获取角色选择框列表
     *
     * @param userId 用户ID
     * @return 选中角色ID列表
     */
    @Override
    public List<Long> selectRoleListByUserId(Long userId) {
        return roleMapper.selectRoleListByUserId(userId);
    }

    @Override
    public List<RoleVo> selectRolesByUserIds(Long... userIds) {
        return roleMapper.selectRolesByUserIds(userIds);
    }

    /**
     * 通过角色ID查询角色
     *
     * @param roleId 角色ID
     * @return 角色对象信息
     */
    @Override
    public SysRoleDO selectRoleById(Long roleId) {
        return roleMapper.selectRoleById(roleId);
    }

    /**
     * 校验角色名称是否唯一
     *
     * @param role 角色信息
     * @return 结果
     */
    @Override
    public boolean checkRoleNameUnique(SysRoleDO role) {
        Long roleId = BeanUtils.isNull(role.getRoleId()) ? -1L : role.getRoleId();
        SysRoleDO info = roleMapper.checkRoleNameUnique(role.getRoleName());
        if (BeanUtils.isNotNull(info) && info.getRoleId().longValue() != roleId.longValue()) {
            return UserCode.NOT_UNIQUE;
        }
        return UserCode.UNIQUE;
    }

    /**
     * 校验角色权限是否唯一
     *
     * @param role 角色信息
     * @return 结果
     */
    @Override
    public boolean checkRoleKeyUnique(SysRoleDO role) {
        Long roleId = BeanUtils.isNull(role.getRoleId()) ? -1L : role.getRoleId();
        SysRoleDO info = roleMapper.checkRoleKeyUnique(role.getRoleKey());
        if (BeanUtils.isNotNull(info) && info.getRoleId().longValue() != roleId.longValue()) {
            return UserCode.NOT_UNIQUE;
        }
        return UserCode.UNIQUE;
    }

    /**
     * 校验角色是否允许操作
     *
     * @param role 角色信息
     */
    @Override
    public void checkRoleAllowed(SysRoleDO role) {
        if (BeanUtils.isNotNull(role.getRoleId()) && role.isAdmin()) {
            throw new ServiceException("不允许操作超级管理员角色");
        }
    }

    /**
     * 校验角色是否有数据权限
     *
     * @param roleId 角色id
     */
    @Override
    public void checkRoleDataScope(Long roleId) {
        if (!SystemContext.isPlate()) {
            SysRoleDO role = new SysRoleDO();
            role.setRoleId(roleId);
            List<SysRoleDO> roles = SpringUtils.getAopProxy(this).selectRoleList(role);
            if (BeanUtils.isNull(roles)) {
                throw new ServiceException("没有权限访问角色数据！");
            }
        }
    }

    /**
     * 通过角色ID查询角色使用数量
     *
     * @param roleId 角色ID
     * @return 结果
     */
    @Override
    public int countUserRoleByRoleId(Long roleId) {
        return userRoleMapper.countUserRoleByRoleId(roleId);
    }

    /**
     * 新增保存角色信息
     *
     * @param role 角色信息
     * @return 结果
     */
    @Override
    @Transactional
    public int insertRole(SysRoleDO role) {
        // 新增角色信息
        roleMapper.insertRole(role);
        return insertRoleMenu(role);
    }

    /**
     * 修改保存角色信息
     *
     * @param role 角色信息
     * @return 结果
     */
    @Override
    @Transactional
    public int updateRole(SysRoleDO role) {
        // 修改角色信息
        roleMapper.updateRole(role);
        // 删除角色与菜单关联
        roleMenuMapper.deleteRoleMenuByRoleId(role.getRoleId());
        return insertRoleMenu(role);
    }

    /**
     * 修改角色状态
     *
     * @param role 角色信息
     * @return 结果
     */
    @Override
    public int updateRoleStatus(SysRoleDO role) {
        return roleMapper.updateRole(role);
    }

    /**
     * 修改数据权限信息
     *
     * @param role 角色信息
     * @return 结果
     */
    @Override
    @Transactional
    public int authDataScope(SysRoleDO role) {
        // 修改角色信息
        roleMapper.updateRole(role);
        // 删除角色与部门关联
        roleDeptMapper.deleteRoleDeptByRoleId(role.getRoleId());
        // 新增角色和部门信息（数据权限）
        return insertRoleDept(role);
    }

    /**
     * 新增角色菜单信息
     *
     * @param role 角色对象
     */
    public int insertRoleMenu(SysRoleDO role) {
        int rows = 1;
        // 新增用户与角色管理
        List<SysRoleMenuDO> list = new ArrayList<SysRoleMenuDO>();
        for (Long menuId : role.getMenuIds()) {
            SysRoleMenuDO rm = new SysRoleMenuDO();
            rm.setRoleId(role.getRoleId());
            rm.setMenuId(menuId);
            list.add(rm);
        }
        if (list.size() > 0) {
            rows = roleMenuMapper.batchRoleMenu(list);
        }
        return rows;
    }

    /**
     * 新增角色部门信息(数据权限)
     *
     * @param role 角色对象
     */
    public int insertRoleDept(SysRoleDO role) {
        int rows = 1;
        // 新增角色与部门（数据权限）管理
        List<SysRoleDeptDO> list = new ArrayList<SysRoleDeptDO>();
        for (Long deptId : role.getDeptIds()) {
            SysRoleDeptDO rd = new SysRoleDeptDO();
            rd.setRoleId(role.getRoleId());
            rd.setDeptId(deptId);
            list.add(rd);
        }
        if (list.size() > 0) {
            rows = roleDeptMapper.batchRoleDept(list);
        }
        return rows;
    }

    /**
     * 通过角色ID删除角色
     *
     * @param roleId 角色ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteRoleById(Long roleId) {
        // 删除角色与菜单关联
        roleMenuMapper.deleteRoleMenuByRoleId(roleId);
        // 删除角色与部门关联
        roleDeptMapper.deleteRoleDeptByRoleId(roleId);
        return roleMapper.deleteRoleById(roleId);
    }

    /**
     * 批量删除角色信息
     *
     * @param roleIds 需要删除的角色ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteRoleByIds(Long[] roleIds) {
        for (Long roleId : roleIds) {
            checkRoleAllowed(new SysRoleDO(roleId));
            checkRoleDataScope(roleId);
            SysRoleDO role = selectRoleById(roleId);
            if (countUserRoleByRoleId(roleId) > 0) {
                throw new ServiceException(String.format("%1$s已分配,不能删除", role.getRoleName()));
            }
        }
        // 删除角色与菜单关联
        roleMenuMapper.deleteRoleMenu(roleIds);
        // 删除角色与部门关联
        roleDeptMapper.deleteRoleDept(roleIds);
        return roleMapper.deleteRoleByIds(roleIds);
    }

    /**
     * 取消授权用户角色
     *
     * @param userRole 用户和角色关联信息
     * @return 结果
     */
    @Override
    public int deleteAuthUser(SysUserRoleDO userRole) {
        return userRoleMapper.deleteUserRoleInfo(userRole);
    }

    /**
     * 批量取消授权用户角色
     *
     * @param roleId  角色ID
     * @param userIds 需要取消授权的用户数据ID
     * @return 结果
     */
    @Override
    public int deleteAuthUsers(Long roleId, Long[] userIds) {
        return userRoleMapper.deleteUserRoleInfos(roleId, userIds);
    }

    /**
     * 批量选择授权用户角色
     *
     * @param roleId  角色ID
     * @param userIds 需要授权的用户数据ID
     * @return 结果
     */
    @Override
    public int insertAuthUsers(Long roleId, Long[] userIds) {
        // 新增用户与角色管理
        List<SysUserRoleDO> list = new ArrayList<SysUserRoleDO>();
        for (Long userId : userIds) {
            SysUserRoleDO ur = new SysUserRoleDO();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            list.add(ur);
        }
        return userRoleMapper.batchUserRole(list);
    }

    /**
     * @param roleCode 角色代码
     * @Title selectRoleByRoleCode
     * @Desc 根据角色代码找到角色ID
     * @Date 2024-05-31 11:52:38.194
     * @Return Long 角色ID
     */
    @Override
    public Long selectRoleByRoleCode(String roleCode) {
        return roleMapper.selectRoleByRoleKey(roleCode);
    }
}

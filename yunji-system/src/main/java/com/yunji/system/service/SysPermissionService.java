package com.yunji.system.service;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.yunji.common.model.domain.ISysRolePermissionSet;
import com.yunji.common.model.domain.SysUserDO;
import com.yunji.common.model.dto.LoginInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 用户权限处理
 *
 * @author yunji
 */
@Component
public class SysPermissionService {
    @Autowired
    private ISysRoleService roleService;

    @Autowired
    private ISysMenuService menuService;

    /**
     * 获取角色数据权限
     *
     * @param user 用户信息
     * @return 角色权限信息
     */
    public Set<String> getRolePermission(SysUserDO user) {
        Set<String> roles = new HashSet<String>();
        // 管理员拥有所有权限
        if (user.isAdmin()) {
            roles.add("admin");
        } else {
            roles.addAll(roleService.selectRolePermissionByUserId(user.getUserId()));
        }
        return roles;
    }

    /**
     * 获取菜单数据权限
     *
     * @param user 用户信息
     * @return 菜单权限信息
     */
    public Set<String> getMenuPermission(SysUserDO user) {
        if (CollectionUtils.isEmpty(user.getRoles()))
            return Sets.newHashSet();
        return getMenuPermission(user.isAdmin(), Lists.newArrayList(user.getRoles()), user.getUserId());
    }

    public Set<String> getMenuPermission(LoginInfo login) {
        if (CollectionUtils.isEmpty(login.getRoles()))
            return Sets.newHashSet();
        return getMenuPermission(login.isAdmin(), Lists.newArrayList(login.getRoles()), login.getUserId());
    }


    public Set<String> getMenuPermission(boolean isAdmin, List<ISysRolePermissionSet> roles, Long userId) {
        Set<String> perms = new HashSet<>();
        // 管理员拥有所有权限
        if (isAdmin) {
            perms.add("*:*:*");
        } else {
            if (!CollectionUtils.isEmpty(roles)) {
                // 多角色设置permissions属性，以便数据权限匹配权限
                for (ISysRolePermissionSet role : roles) {
                    Set<String> rolePerms = menuService.selectMenuPermsByRoleId(role.getRoleId());
                    role.setPermissions(rolePerms);
                    perms.addAll(rolePerms);
                }
            } else {
                perms.addAll(menuService.selectMenuPermsByUserId(userId));
            }
        }
        return perms;
    }
}

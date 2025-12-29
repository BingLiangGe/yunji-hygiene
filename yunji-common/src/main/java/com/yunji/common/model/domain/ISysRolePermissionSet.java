package com.yunji.common.model.domain;

import java.util.Set;

/**
 * @author : peter-zhu
 * @date : 2025/8/2 16:04
 * @description : TODO
 **/
public interface ISysRolePermissionSet {
    Long getRoleId();

    void setPermissions(Set<String> rolePerms);
}

package com.yunji.common.model.dto;

import com.yunji.common.model.domain.ISysRolePermissionSet;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Set;

/**
 * @author : peter-zhu
 * @date : 2024/12/31 09:25
 * @description : TODO
 **/
@Data
public class SysRoleDTO implements ISysRolePermissionSet {
    private Long roleId;
    private String roleName;
    private String roleKey;
    private Integer roleSort;
    private Long belongId;
    private String dataScope;
    @ApiModelProperty("角色菜单权限")
    private Set<String> permissions;
}

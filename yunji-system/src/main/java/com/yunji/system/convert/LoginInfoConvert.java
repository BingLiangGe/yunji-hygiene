package com.yunji.system.convert;

import com.google.common.collect.Lists;
import com.yunji.common.enums.common.UserType;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.model.domain.MemberDO;
import com.yunji.common.model.domain.StaffDO;
import com.yunji.common.model.domain.SysUserDO;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.system.context.SysCommonService;
import org.springframework.util.CollectionUtils;

/**
 * @author : peter-zhu
 * @date : 2024/12/30 15:18
 * @description : TODO
 **/
public class LoginInfoConvert {

    public static LoginInfo convertLoginInfo(SysUserDO userDO) {
        ServiceException.throwException(userDO == null, "不存在的平台用户");
        LoginInfo loginInfo = new LoginInfo();
        //loginInfo.setLoginType(LoginClientTypeEnum.SYSTEM_PC);
        loginInfo.setUserId(userDO.getUserId());
        loginInfo.setParentId(userDO.getParentId());
        loginInfo.setUsername(userDO.getUserName());
        loginInfo.setPassword(userDO.getPassword());
        loginInfo.setNickname(userDO.getNickName());
        loginInfo.setRealName(userDO.getNickName());
        loginInfo.setBelongId(userDO.getBelongId());
        loginInfo.setBelongName(SysCommonService.getBelongName(userDO.getBelongId()));
//        loginInfo.setAgentId(userDO.getAgentId());
        loginInfo.setDeptId(userDO.getDeptId());
        loginInfo.setPhone(userDO.getPhonenumber());
        loginInfo.setUserType(userDO.getUserType());
        loginInfo.setCreateTime(userDO.getCreateTime());
        loginInfo.setRoles(SysCommonService.getRoleListByUserId(userDO.getUserId()));
        loginInfo.setMaster(userDO.getMainAccount().equals(1));
        loginInfo.setOpenid(userDO.getOpenid());
        loginInfo.setStatus(userDO.getStatus());
        ServiceException.throwException(!loginInfo.isAdmin() && CollectionUtils.isEmpty(loginInfo.getRoles()), "当前登录没有角色");
        return loginInfo;
    }

    public static LoginInfo convertLoginInfo(StaffDO staff) {
        ServiceException.throwException(staff == null, "不存在的员工");
        LoginInfo loginInfo = new LoginInfo();
        //loginInfo.setLoginType(LoginClientTypeEnum.SYSTEM_APP);
        loginInfo.setUserId(staff.getId());
        loginInfo.setUsername(staff.getStaffId());
        loginInfo.setPassword(staff.getStaffPwd());
        loginInfo.setNickname(staff.getStaffName());
        loginInfo.setRealName(staff.getStaffName());
        loginInfo.setBelongId(staff.getBelongId());
        loginInfo.setBelongName(SysCommonService.getBelongName(staff.getBelongId()));
        loginInfo.setAgentId(staff.getAgentId());
        //loginInfo.setDeptId(staff.getDeptId());
        loginInfo.setSiteId(staff.getManagerId());
        loginInfo.setPhone(staff.getStaffTel());
        loginInfo.setUserType(UserType.STAFF.getCode());
        loginInfo.setCreateTime(staff.getCreateTime());
        loginInfo.setTestStatus(staff.getTestStatus());
        loginInfo.setStatus(staff.getStatus());
        loginInfo.setOpenid(staff.getOpenid());
        loginInfo.setRoles(Lists.newArrayList(SysCommonService.getStaffRole()));
        ServiceException.throwException(!loginInfo.isAdmin() && CollectionUtils.isEmpty(loginInfo.getRoles()), "当前登录没有角色");
        return loginInfo;
    }


    public static LoginInfo convertLoginInfo(MemberDO member) {
        ServiceException.throwException(member == null, "不存在的客户");
        LoginInfo loginInfo = new LoginInfo();
        //loginInfo.setLoginType(LoginClientTypeEnum.CUSTOMER_APP);
        loginInfo.setOpenid(member.getOpenid());
        loginInfo.setUserId(member.getId());
        loginInfo.setUsername(member.getPhone());
        loginInfo.setNickname(member.getName());
        loginInfo.setRealName(member.getName());
        loginInfo.setPhone(member.getPhone());
        loginInfo.setUserType(UserType.USER.getCode());
        loginInfo.setCreateTime(member.getCreateTime());
        loginInfo.setStatus(member.getStatus());
        loginInfo.setAvatar(member.getAvatar());
        return loginInfo;
    }

}

package com.yunji.common.enums.common;

import com.yunji.common.utils.bean.BeanUtils;
import lombok.Getter;

@Getter
public enum UserType {
    UNEXPECTED_OPEN("NONE", "贼", false),
    NONE("-1", "无", false),
    PLATE("00", "平台", true),
    AGENT("11", "代理商", true),
    STAFF("12", "员工", false),
    SITE("13", "网点", true),
    USER("21", "客户", false);
    private final String code;
    private final String text;
    private final boolean sysUser;

    public static boolean isMember(String code) {
        return UserType.USER.getCode().equals(code);
    }

    public static boolean isSysUser(String code) {
        for (UserType userType : UserType.values()) {
            if (userType.getCode().equals(code)) {
                return userType.sysUser;
            }
        }
        return false;
    }

    public static boolean isAgentOrSite(String code) {
        return UserType.AGENT.getCode().equals(code) || UserType.SITE.getCode().equals(code);
    }

    public static boolean isSite(String code) {
        return UserType.SITE.getCode().equals(code);
    }

    public static boolean isStaff(String code) {
        return UserType.STAFF.getCode().equals(code);
    }


    public static boolean isAgentOrSiteOrStaff(String userType) {
        return isAgentOrSite(userType) || UserType.STAFF.getCode().equals(userType);
    }

    UserType(String code, String text, boolean sysUser) {
        this.code = code;
        this.text = text;
        this.sysUser = sysUser;
    }

    public static String getText(String code) {
        if (BeanUtils.isNull(code)) {
            return null;
        }
        UserType[] enums = UserType.values();
        for (UserType e : enums) {
            if (e.code.equals(code)) {
                return e.text;
            }
        }
        return null;
    }


    public static boolean isAgent(String userType) {
        return UserType.AGENT.getCode().equals(userType);
    }
}

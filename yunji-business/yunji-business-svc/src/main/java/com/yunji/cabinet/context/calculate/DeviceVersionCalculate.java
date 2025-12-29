package com.yunji.cabinet.context.calculate;

import com.yunji.common.base.Triple;
import com.yunji.common.enums.common.ErrorEnum;
import com.yunji.common.utils.bean.BeanUtils;
import org.springframework.util.Assert;

public class DeviceVersionCalculate {

    // version=LC-SZJ-01-030-V25090518
    public static Triple<String, String, String> getTaskCheckParam(String version) {
        Assert.isTrue(BeanUtils.isNotNull(version), ErrorEnum.BUSINESS_712012.getText());
        String[] split = version.split("-");
        Assert.isTrue(split.length == 5, ErrorEnum.BUSINESS_712011.getText());
        return new Triple<>(split[2], split[3], split[4].substring(1));
    }

    // version=LC-SZJ-01-030-V25090518 return=LC-SZJ-01-030
    public static String getVersionPrefix(String version) {
        String[] parts = version.split("-");
        if (parts.length >= 4)
            return String.join("-", parts[0], parts[1], parts[2], parts[3]);
        return version;
    }

    // reportVersion=LC-SZJ-01-030-V25090518  fileVersion=V25090518
    public static boolean versionCompare(String reportVersion, String fileVersion) {
        if (reportVersion == null || fileVersion == null)
            return false;
        String currentV = fileVersion.substring(1);
        int idx = reportVersion.lastIndexOf("-V");
        String reportV = reportVersion.substring(idx + 2);
        return currentV.compareTo(reportV) > 0;
    }
}

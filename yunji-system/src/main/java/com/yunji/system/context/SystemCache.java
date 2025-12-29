package com.yunji.system.context;

import com.yunji.system.service.ISysConfigService;
import com.yunji.system.service.ISysDictDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SystemCache {

    private static ISysDictDataService sysDictDataService;
    private static ISysConfigService sysConfigService;

    @Autowired
    protected void setSysConfigService(ISysConfigService sysConfigService) {
        SystemCache.sysConfigService = sysConfigService;
    }

    @Autowired
    protected void setSysDictDataService(ISysDictDataService sysDictDataService) {
        SystemCache.sysDictDataService = sysDictDataService;
    }

    public static String getConfigValue(String key) {
        return sysConfigService.selectConfigByKey(key);
    }

    public static String getSiteTypeName(Integer siteType) {
        return sysDictDataService.selectDictLabel("site_type", siteType.toString());
    }

    public static String getScaleTypeName(Integer scaleType) {
        return sysDictDataService.selectDictLabel("staff_scale", scaleType.toString());
    }

//    public static BigDecimal getCabinetTypeHeight(Integer typeId){
//        String height = sysDictDataService.selectRemark("container_type", String.valueOf(typeId));
//        String regEx = "\\d+";
//        Matcher matcher = Pattern.compile(regEx).matcher(height);
//        String group = "";
//        while (matcher.find()) {
//             group = matcher.group();
//        }
//        return new BigDecimal(group);
//    }

}

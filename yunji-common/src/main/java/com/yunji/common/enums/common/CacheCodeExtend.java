package com.yunji.common.enums.common;

import com.yunji.common.constant.CacheCode;
import lombok.Getter;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.common.enums
 * @Title: Paramenum
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-19 16:31:51      V1.0        HuaAo       新建类
 */

@Getter
public enum CacheCodeExtend {
    PARAM_001001(CacheCode.OPERATE_STOCK + "operate_type", "库存开关"),
    PARAM_001002(CacheCode.OPERATE_STOCK + "business_id", "业务单ID"),
    PARAM_001003(CacheCode.OPERATE_STOCK + "sub_msg", "报错信息");

    private final String param;
    private final String info;

    CacheCodeExtend(String param, String info) {
        this.param = param;
        this.info = info;
    }

}

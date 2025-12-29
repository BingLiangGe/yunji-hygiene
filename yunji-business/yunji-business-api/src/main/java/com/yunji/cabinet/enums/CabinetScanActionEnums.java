package com.yunji.cabinet.enums;

import com.yunji.common.base.BaseEnum;
import lombok.Getter;

/**
 * @author : peter-zhu
 * @date : 2024/12/23 19:24
 * @description : TODO
 **/
@Getter
public enum CabinetScanActionEnums implements BaseEnum<Integer> {

    OFFLINE(0, "离线"),
    ORDER(1, "下单"),
    QUERY_PRODUCT(2, "查看商品"),
    ONLINE(3, "在线"),
    CLICK_BUY(4, "点击购买");
    private final Integer code;
    private final String value;

    CabinetScanActionEnums(Integer code, String value) {
        this.code = code;
        this.value = value;
    }
}

package com.yunji.common.model.params;

import com.yunji.common.enums.common.NoticeTypes;

import java.util.Arrays;
import java.util.List;

public final class NoticeBiz {
    private NoticeBiz() {}
    /** 统计口径中排除的类型：改价(2)、仓库预警(3) */
    public static final List<Integer> EXCLUDED_FROM_STATS = Arrays.asList(
            NoticeTypes.CHANGE_PRICE.getCode(), // 2
            NoticeTypes.STOCK_WARM.getCode()    // 3
    );
}

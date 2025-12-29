package com.yunji.aggregate.model.vo.analysis;

import lombok.Data;

/**
 * @author : peter-zhu
 * @date : 2024/12/24 11:30
 * @description : TODO
 **/
@Data
public class ScanStatisticsGroupVO {
    private String time;
    private int scanTimes;
    private int orderTimes;
    private int queryProductTimes;
    private int onlineTimes;

    public int getOfflineTimes() {
        return getScanTimes() - getOnlineTimes();
    }
}

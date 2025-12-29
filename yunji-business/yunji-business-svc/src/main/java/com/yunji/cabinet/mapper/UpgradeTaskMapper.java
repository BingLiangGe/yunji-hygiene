package com.yunji.cabinet.mapper;


import com.github.yulichang.base.MPJBaseMapper;
import com.yunji.cabinet.domain.UpgradeTaskDO;
import org.apache.ibatis.annotations.Select;

public interface UpgradeTaskMapper extends MPJBaseMapper<UpgradeTaskDO> {
    @Select({"UPDATE tt_upgrade_task ts SET ts.task_status = 3,ts.close_time = NOW() " ,
            " WHERE ts.task_code = ( SELECT task_code FROM tb_upgrade_info WHERE info_id=#{infoId}) " ,
            " AND NOT EXISTS ( SELECT  inf.info_id FROM tb_upgrade_info inf WHERE ts.task_code = inf.task_code" ,
            " AND inf.info_status IN (0,1,2) )"})
    void finishTask(Long infoId);

    @Select({"UPDATE tt_upgrade_task ts SET ts.task_status = 2,ts.start_time = NOW() " ,
            " WHERE ts.task_code = (SELECT task_code FROM tb_upgrade_info WHERE info_id=#{infoId}) " ,
            " AND ts.task_status IN (1) "})
    void startUpgrade(Long infoId);
}

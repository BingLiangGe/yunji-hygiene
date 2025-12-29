package com.yunji.cabinet.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.yunji.cabinet.domain.CabinetCycleDO;
import com.yunji.cabinet.domain.DeviceEventDO;
import com.yunji.cabinet.params.DeviceEventParam;
import com.yunji.common.annotation.DataScope;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @version 1.0
 * @Project yunji-hygiene
 * @Package com.yunji.cabinet.mapper
 * @FileName CabinetRecordsMapper.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-03-30 19:50:14
 * @Description 操作日志记录数据交互
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * ·HuaAo				2024-03-30 19:50:14		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
public interface DeviceMapper extends MPJBaseMapper<DeviceEventDO> {


    @DataScope
    @Select({"<script>SELECT DISTINCT ${param.searchFiled} FROM t_container_logs cl ",
            "<where><if test='param.containerName != null'>AND cl.container_name LIKE concat('%',#{param.containerName},'%')</if>",
            " <if test='param.userName != null'>AND cl.user_name LIKE concat('%',#{param.userName},'%')</if>",
            " <if test='param.siteName != null'>AND cl.site_name LIKE concat('%',#{param.siteName},'%')</if>",
            "</where></script>"})
    List<String> searchTableField(@Param("param") DeviceEventParam param);

    @Select("SELECT * FROM tl_ct_container_cycle c1 WHERE c1.id=(SELECT MAX(c2.id) FROM tl_ct_container_cycle c2 WHERE c2.chip_imei=#{imei})")
    CabinetCycleDO getNewestCycle(String imei);

    @Select({"insert into `tl_device_event` (" ,
            "`event_param`,`event_data_id`,`event_data_code`,`event_type`,`event_cmd`,`imei`,`belong_id`,`user_id`,`user_type`,`real_name`,`phone`," ,
            "`agent_id`,`agent_name`,`site_id`,`site_name`,`location_id`,`location_name`,`container_id`,`container_type`,`container_name`," ,
            "`before_cmd`,`after_cmd`,`finish_status`)" ,
            "select '{}' event_param,-1 event_data_id,UUID() event_data_code,'UNEXPECTED_OPEN' event_type,'OPEN_SHIPPING' event_cmd,c.chip_imei imei," ,
            "IFNULL(c.belong_id,-1) as belong_id,-1 user_id,'NONE' user_type,'NONE' real_name,'NONE' phone," ,
            "IFNULL(agent.id,-1) as agent_id,IFNULL(agent.agent_name,'无') as agent_name," ,
            "IFNULL(site.id,-1) as site_id,IFNULL(site.site_name,'无') as site_name,IFNULL(l.location_id,-1) as location_id,IFNULL(l.location_name,'无') as location_name," ,
            "c.container_id,c.type_code container_type,c.container_name,'{}' before_cmd,#{afterCmd} after_cmd,1 finish_status " ,
            "from t_container c left join t_site site on site.id=c.site_id left join s_agent_user agent on agent.id=c.agent_id " ,
            " left join tm_site_location l on l.location_id=c.location_id " ,
            "where c.del_flag=0 and c.chip_imei=#{imei}"})
    int addStealEvent(String imei, String afterCmd);


    // 从 t_container 拿当前电量（字段名按你库里来，若是 battle_level 就改掉）
    @Select("SELECT c.battle_level " +
            "FROM t_container c " +
            "WHERE c.chip_imei = #{imei} AND c.del_flag = 0 " +
            "LIMIT 1")
    Integer selectLatestBatteryLevelByImei(@Param("imei") String imei);

    // 兜底：拿最后一条开补货事件的 event_param JSON，解析 battleLevel
    @Select("SELECT t.event_param " +
            "FROM tl_device_event t " +
            "WHERE t.imei = #{imei} " +
            "  AND t.event_type = 'STAFF_RESTOCK' " +
            "  AND t.event_cmd  = 'OPEN_RESTOCK' " +
            "ORDER BY t.create_time DESC " +
            "LIMIT 1")
    String selectLastEventParamJson(@Param("imei") String imei);
}


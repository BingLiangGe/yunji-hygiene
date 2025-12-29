package com.yunji.cabinet.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.yunji.cabinet.domain.TakeDeliveryDO;
import com.yunji.cabinet.params.RecordParam;
import com.yunji.cabinet.vo.TakeDeliveryVO;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ITakeDeliveryMapper extends MPJBaseMapper<TakeDeliveryDO> {

    @Select("<script> select ttd.*,tms.location_name from tl_take_delivery ttd " +
            " left join tm_site_location tms on ttd.location_id = tms.location_id where ttd.del_flag =0 and take_status = 1 " +
            " <if test='containerId != null'> and ttd.container_id = #{containerId}  </if>" +
            " <if test='siteId != null'> and ttd.site_id = #{siteId} </if>" +
            " <if test='agentId != null'> and ttd.agent_id = #{agentId} </if> " +
            " <if test='userName != null'> and ttd.user_name like concat('%',#{userName},'%') </if>" +
            " <if test='userTel != null'> and ttd.user_tel like concat('%',#{userTel},'%') </if>" +
            " <if test='containerName != null'> and ttd.container_name like concat('%',#{containerName},'%') </if>" +
            " <if test='locationName != null'> and tms.location_name like concat('%',#{locationName},'%') </if>" +
            " <if test='startTime != null'> and ttd.start_time &gt;= #{startTime} </if>" +
            " <if test='endTime != null'> and ttd.start_time &lt;= #{endTime} </if>" +
            " <if test='userId != null'> and ttd.user_id = #{userId} </if>" +
            " <if test='userType != null'> and ttd.user_type =#{userType} </if>" +
            " ${orderSql} </script>")
    List<TakeDeliveryVO> searchPageList(RecordParam param);
}

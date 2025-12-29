package com.yunji.base.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.yunji.base.vo.SiteLocationVO;
import com.yunji.common.model.domain.SiteLocationDO;
import org.apache.ibatis.annotations.Select;

import java.util.List;


public interface ISiteLocationMapper extends MPJBaseMapper<SiteLocationDO> {

    @Select("SELECT tm.*, ty.location_type_name, " +
            " (SELECT count(1) FROM t_container t WHERE t.location_id = tm.location_id AND t.del_flag =0) as containerNums" +
            " FROM  tr_staff_location ts, tm_site_location tm,tm_site_location_type ty" +
            " WHERE ts.location_id = tm.location_id AND tm.location_type_id = ty.location_type_id AND tm.del_flag = 0 AND ts.staff_id = #{staffId} ")
    List<SiteLocationVO> getLocationByStaffId(Long staffId);
}

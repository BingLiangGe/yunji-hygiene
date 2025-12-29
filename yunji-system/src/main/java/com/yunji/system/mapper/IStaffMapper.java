package com.yunji.system.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.yunji.common.annotation.DataScope;
import com.yunji.common.base.Triple;
import com.yunji.common.event.entity.BalanceAmountDTO;
import com.yunji.common.model.domain.StaffDO;
import com.yunji.common.model.dto.StaffFiledDTO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Package com.yunji.user.mapper
 * FileName:	StaffMapper.java
 * Copyright:	Copyright © 2024 云集互联 All Rights Reserved
 * Company:		云集互联
 * @version: 1.0
 * @since: JDK 1.8.0_202
 * Create at:   2024-04-07 02:09:44
 * Description:
 * 员工信息
 * Modification History:
 * Author					Date					Version         Description
 * -------------------------------------------------------------------------------------
 * HuaAo0803@163.com	2024-04-07 02:09:44     1.0             1.0 Version
 */
public interface IStaffMapper extends MPJBaseMapper<StaffDO> {

    @DataScope
    @Select({"<script>SELECT DISTINCT ${searchFiled} FROM staff s LEFT JOIN v3_belong b ON s.belong_id = b.belong_id",
            " LEFT JOIN s_agent_user au ON b.agent_id = au.id LEFT JOIN t_site ts ON b.site_id = ts.id WHERE s.del_flag=0 AND b.del_flag=0",
            "<if test='agentId != null'>AND b.agent_id = #{agentId}</if>",
            "<if test='siteId != null'>AND b.site_id = #{siteId}</if>",
            "<if test='staffName != null'>AND s.staff_name LIKE concat('%',#{staffName},'%')</if>",
            "<if test='staffTel != null'>AND s.staff_tel LIKE concat('%',#{staffTel},'%')</if>",
            "<if test='agentName != null'>AND au.agent_name LIKE concat('%',#{agentName},'%')</if>",
            "<if test='siteName != null'>AND ts.site_name LIKE concat('%',#{siteName},'%')</if></script>"})
    List<String> searchTableField(StaffFiledDTO param);

    @Select("select id account_id,staff_name account_name,remain_amount,frozen_amount,cash_amount,earn_amount,refund_amount from staff where id=#{accountId}")
    BalanceAmountDTO getAccount(Long accountId);

    @Select("select s.id first,sl.location_id second,s.scale_ratio third from tr_staff_location sl,staff s where s.id=sl.staff_id" +
            " and sl.location_id in (select location_id from  tr_staff_location where staff_id=#{staffId}) and s.del_flag=0")
    List<Triple<Long, Long, BigDecimal>> listStaffExceed(Long staffId);

    @Select("select * from staff where del_flag=0 and staff_id=#{username}")
    StaffDO getStaff(String username);

    @Update("update staff set openid=#{openid},unionid=#{unionid} where id=#{userId}")
    boolean updateOpenId(@Param("userId") Long userId, @Param("openid") String openid, @Param("unionid") String unionid);

    @Select("select sta.id from staff sta,tm_site_location tsl where sta.manager_id = tsl.site_id and sta.del_flag=0 and tsl.location_id=#{locationId}" +
            " and not exists(select 1 from tr_staff_location tsl2 where tsl2.staff_id=sta.id and tsl2.location_id=#{locationId}) ")
    List<Long> listUnDeployStaffIdByLid(Long locationId);
}

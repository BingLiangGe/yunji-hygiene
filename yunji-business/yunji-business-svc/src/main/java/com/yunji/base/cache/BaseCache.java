package com.yunji.base.cache;

import com.yunji.base.domain.SiteLocationTypeDO;
import com.yunji.base.service.*;
import com.yunji.cabinet.service.impl.ContainerLimitService;
import com.yunji.common.model.domain.*;
import com.yunji.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author : peter-zhu
 * @date : 2024/12/6 17:10
 * @description : TODO
 **/
@Service
public class BaseCache {

    //基础数据模块
    private static ISysUserService sysUserService;
    private static StaffService staffService;
    private static BelongService belongService;
    private static AgentService agentService;
    private static SiteService siteService;
    private static MemberService memberService;
    private static SiteLocationService siteLocationService;
    private static SiteLocationTypeService siteLocationTypeService;
    private static ContainerLimitService containerLimitService;

    @Autowired
    protected void setContainerLimitService(ContainerLimitService containerLimitService) {
        BaseCache.containerLimitService = containerLimitService;
    }

    @Autowired
    protected void setMemberService(MemberService memberService) {
        BaseCache.memberService = memberService;
    }

    @Autowired
    protected void setStaffService(StaffService staffService) {
        BaseCache.staffService = staffService;
    }

    @Autowired
    protected void setSiteService(SiteService siteService) {
        BaseCache.siteService = siteService;
    }

    @Autowired
    protected void setSysUserService(ISysUserService sysUserService) {
        BaseCache.sysUserService = sysUserService;
    }

    @Autowired
    protected void setBelongService(BelongService belongService) {
        BaseCache.belongService = belongService;
    }

    @Autowired
    protected void setAgentService(AgentService agentService) {
        BaseCache.agentService = agentService;
    }

    @Autowired
    protected void setSiteLocationService(SiteLocationService siteLocationService) {
        BaseCache.siteLocationService = siteLocationService;
    }

    @Autowired
    protected void setSiteLocationTypeService(SiteLocationTypeService siteLocationTypeService) {
        BaseCache.siteLocationTypeService = siteLocationTypeService;
    }

    public static Integer getCellingQuantity(Long productId, String containerType) {
        return containerLimitService.getQuantity(productId, containerType);
    }

    //FIXME 这里需要写入redis缓存
    public static SysUserDO getUser(Long userId) {
        return sysUserService.selectUserById(userId);
    }

    //FIXME 这里需要写入redis缓存
    public static SysUserDO getUserByBelongId(Long belongId) {
        return sysUserService.selectUserById(belongService.getById(belongId).getUserId());
    }


    public static String getUserName(Long userId) {
        return Optional.ofNullable(getUser(userId)).map(SysUserDO::getUserName).orElse(null);
    }

    //FIXME 这里需要写入redis缓存
    public static BelongDO getBelong(Long belongId) {
        return belongService.getById(belongId);
    }

    public static String getBelongType(Long belongId){
        return Optional.ofNullable(getBelong(belongId)).map(BelongDO::getBelongType).orElse(null);
    }

    public static String getBelongName(Long belongId) {
        return Optional.ofNullable(belongService.getById(belongId)).map(BelongDO::getBelongName).orElse(null);
    }

    public static BelongDO getBelongByAgentId(Long belongId) {
        return belongService.getByAgentId(belongId);
    }

    public static BelongDO getBelongBySiteId(Long siteId) {
        return belongService.getBySiteId(siteId);
    }

    //FIXME 这里需要写入redis缓存
    public static AgentDO getAgent(Long agentId) {
        return agentService.getById(agentId);
    }

    public static String getAgentName(Long agentId) {
        return Optional.ofNullable(agentService.getById(agentId)).map(AgentDO::getAgentName).orElse(null);
    }

    //FIXME 这里需要写入redis缓存
    public static SiteDO getSite(Long siteId) {
        return siteService.getById(siteId);
    }

    public static String getSiteName(Long siteId) {
        return Optional.ofNullable(getSite(siteId)).map(SiteDO::getSiteName).orElse(null);
    }

    public static String getSiteTel(Long siteId) {
        return Optional.ofNullable(getSite(siteId)).map(SiteDO::getSiteTel).orElse(null);
    }

    public static StaffDO getStaff(Long staffId) {
        return staffService.getById(staffId);
    }

    public static String getStaffName(Long staffId) {
        return Optional.ofNullable(getStaff(staffId)).map(StaffDO::getStaffName).orElse(null);
    }


    public static MemberDO getMember(Long memberId) {
        return memberService.selectMember(memberId);
    }

    public static String getMemberName(Long memberId) {
        return Optional.ofNullable(getMember(memberId)).map(MemberDO::getName).orElse(null);
    }

    public static SiteLocationDO getSiteLocation(Long locationId) {
        return siteLocationService.select(locationId);
    }

    public static String getSiteLocationName(Long locationId) {
        return Optional.ofNullable(getSiteLocation(locationId)).map(SiteLocationDO::getLocationName).orElse(null);
    }

    public static SiteLocationTypeDO getSiteLocationType(Long siteLocationTypeId) {
        return siteLocationTypeService.select(siteLocationTypeId);
    }

    public static String getSiteLocationTypeName(Long locationTypeId) {
        return Optional.ofNullable(getSiteLocationType(locationTypeId)).map(SiteLocationTypeDO::getLocationTypeName).orElse(null);
    }

}

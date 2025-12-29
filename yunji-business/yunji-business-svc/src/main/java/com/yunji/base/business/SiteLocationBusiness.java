package com.yunji.base.business;

import com.yunji.base.bo.StaffLocationRemoveBO;
import com.yunji.base.business.common.LocationCommonHandler;
import com.yunji.base.cache.BaseCache;
import com.yunji.base.consumer.BaseDataConsumer;
import com.yunji.base.context.convert.SiteLocationConvert;
import com.yunji.base.context.convert.SiteLocationTypeConvert;
import com.yunji.base.domain.StaffLocationDO;
import com.yunji.base.dto.DeployStaffDTO;
import com.yunji.base.dto.SiteLocationDTO;
import com.yunji.base.dto.SiteLocationTypeDTO;
import com.yunji.base.params.SiteLocationParam;
import com.yunji.base.params.SiteLocationTypeParam;
import com.yunji.base.service.SiteLocationService;
import com.yunji.base.service.SiteLocationTypeService;
import com.yunji.base.service.StaffLocationService;
import com.yunji.base.vo.DeployStaffVO;
import com.yunji.base.vo.SiteLocationTypeVO;
import com.yunji.base.vo.SiteLocationVO;
import com.yunji.common.enums.common.ErrorEnum;
import com.yunji.common.enums.common.UserType;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.model.domain.BelongDO;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.system.context.SystemContext;
import io.jsonwebtoken.lang.Assert;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class SiteLocationBusiness {

    @Resource
    private SiteLocationService siteLocationService;

    @Resource
    private BaseDataConsumer baseDataConsumer;

    @Resource
    private StaffLocationService staffLocationService;

    @Resource
    private SiteLocationTypeService locationTypeService;

    @Resource
    private LocationCommonHandler locationCommonBusiness;

    @Transactional
    public Long create(SiteLocationDTO dto) {
        LoginInfo user = SystemContext.getUser();
        if (UserType.SITE.getCode().equals(user.getUserType())) {
            BelongDO belong = BaseCache.getBelong(user.getBelongId());
            dto.setSiteId(belong.getSiteId());
        }
        BelongDO belong = BaseCache.getBelongBySiteId(dto.getSiteId());
        dto.setAgentId(belong.getAgentId());
        dto.setBelongId(belong.getBelongId());
        return siteLocationService.create(SiteLocationConvert.DTOToDO(dto));
    }

    public SiteLocationVO getInfo(Long id) {
        return siteLocationService.getInfo(id);
    }

    public void update(SiteLocationDTO dto) {
        if (dto.getSiteId() != null) {
            BelongDO belong = BaseCache.getBelongBySiteId(dto.getSiteId());
            dto.setBelongId(belong.getBelongId());
        }
        siteLocationService.update(SiteLocationConvert.DTOToDO(dto));
    }

    public void delete(Long... ids) {
        Assert.isTrue(!baseDataConsumer.containerExistsSiteLocation(Arrays.asList(ids)), ErrorEnum.BUSINESS_712007.getText());
        Assert.isTrue(!staffLocationService.existsLocation(Arrays.asList(ids)), ErrorEnum.BUSINESS_612006.getText());
        siteLocationService.delete(Arrays.asList(ids));
    }

    @Transactional(rollbackFor = Exception.class)
    public void deployStaff(DeployStaffDTO dto) {
        staffLocationService.delete(StaffLocationRemoveBO.builder().locationId(dto.getLocationId()).build());
        if (CollectionUtils.isEmpty(dto.getStaffIds())) {
            siteLocationService.modifyStaffScale(dto.getLocationId(), BigDecimal.ZERO);
        } else {
            BigDecimal sumExceed = locationCommonBusiness.sumExceed(dto.getStaffIds());
            ServiceException.throwException(sumExceed.compareTo(new BigDecimal(100)) > 0, "同一个点位下的员工分润比例不能大于百分百");
            Long locationId = dto.getLocationId();
            List<Long> staffIds = dto.getStaffIds();
            List<StaffLocationDO> createList = new ArrayList<>();
            for (Long staffId : staffIds) {
                StaffLocationDO staffLocationDO = new StaffLocationDO();
                staffLocationDO.setStaffId(staffId);
                staffLocationDO.setLocationId(locationId);
                createList.add(staffLocationDO);
            }
            siteLocationService.modifyStaffScale(dto.getLocationId(), sumExceed);
            staffLocationService.batchCreate(createList);
        }
    }

    public List<DeployStaffVO> getDeployStaffIds(Long locationId) {
        List<DeployStaffVO> voList = new ArrayList<>();
        List<Long> staffIds = staffLocationService.listStaffIdByLid(locationId);
        for (Long staffId : staffIds) {
            DeployStaffVO vo = new DeployStaffVO();
            vo.setStaffId(staffId);
            vo.setStaffName(BaseCache.getStaffName(staffId));
            voList.add(vo);
        }
        return voList;
    }

    public List<SiteLocationVO> getLocationList(SiteLocationParam param) {
        //param.setBelongId(SystemContext.getBelongId());
        return siteLocationService.getLocationPageList(param);
    }

    // 不要加事务 先删除 再统计才准
    public void removeStaff(DeployStaffDTO dto) {
        staffLocationService.delete(StaffLocationRemoveBO.builder().locationId(dto.getLocationId()).staffIds(dto.getStaffIds()).build());
        BigDecimal sumExceed = locationCommonBusiness.sumExceed(dto.getLocationId());
        siteLocationService.modifyStaffScale(dto.getLocationId(), sumExceed);
    }

    public List<SiteLocationVO> getLocationByStaffId(Long staffId) {
        return siteLocationService.getLocationByStaffId(staffId);
    }

    @Transactional
    public Long createLocationType(SiteLocationTypeDTO dto) {
        return locationTypeService.create(SiteLocationTypeConvert.DTOToDO(dto));
    }

    public void updateLocationType(SiteLocationTypeDTO dto) {
        locationTypeService.update(SiteLocationTypeConvert.DTOToDO(dto));
    }

    public void deleteLocationType(Long... ids) {
        ServiceException.throwException(siteLocationService.existsLocationType(Arrays.asList(ids)), ErrorEnum.BUSINESS_612007.getText());
        locationTypeService.delete(Arrays.asList(ids));
    }

    public SiteLocationTypeVO getLocationTypeInfo(Long id) {
        return locationTypeService.getInfo(id);
    }

    public List<SiteLocationTypeVO> searchLocationType(SiteLocationTypeParam params) {
        return locationTypeService.searchPage(params);
    }
}

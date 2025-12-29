package com.yunji.base.service;

import com.google.common.collect.Lists;
import com.yunji.base.bo.ChangeBindBO;
import com.yunji.base.bo.StaffAccountModifyBO;
import com.yunji.base.context.convert.StaffConvert;
import com.yunji.base.dao.IStaffDao;
import com.yunji.base.dao.IStaffLocationDao;
import com.yunji.base.dao.IStaffSiteDao;
import com.yunji.base.vo.StaffVO;
import com.yunji.common.base.Triple;
import com.yunji.common.event.entity.BalanceAmountDTO;
import com.yunji.common.model.domain.StaffDO;
import com.yunji.common.model.dto.StaffFiledDTO;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.order.dto.BalancePageDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * @Package com.yunji.user.service.impl
 * FileName:	StaffServiceImpl.java
 * Copyright:	Copyright © 2024 云集互联 All Rights Reserved
 * Company:		云集互联
 * @version: 1.0
 * @since: JDK 1.8.0_202
 * Create at:   2024-04-07 02:06:49
 * Description:
 * 员工接口实现
 * Modification History:
 * Author					Date					Version         Description
 * -------------------------------------------------------------------------------------
 * HuaAo0803@163.com	2024-04-07 02:06:49     1.0             1.0 Version
 */
@Service
public class StaffService {

    @Autowired
    private IStaffDao staffDao;

    @Autowired
    private IStaffSiteDao staffSiteDao;

    @Autowired
    private IStaffLocationDao staffLocationDao;

    public List<StaffDO> listByLocationId(Long locationId) {
        List<Long> staffIds = staffLocationDao.listStaffIdByLid(locationId);
        if (CollectionUtils.isEmpty(staffIds))
            return Lists.newArrayList();
        return staffDao.listByIds(staffIds);
    }

    public List<StaffDO> listByIds(Long... ids) {
        return staffDao.listByIds(Arrays.asList(ids));
    }

    /**
     * @Title select
     * @Desc 获取员工详情
     * @Date 2024-06-04 18:28:57.448
     * @Return Staff 员工详情
     */

//    public Staff select(Staff staff) {
//        StaffParam param = new StaffParam();
//        BeanUtils.clone(staff, param);
//        List<Staff> list = staffDao.search(param);
//        if (BeanUtils.isNull(list)) {
//            return null;
//        }
//        return list.get(0);
//    }
    public StaffDO select(Long id) {
        return staffDao.getById(id);
    }

    /**
     * @param staff 员工信息
     * @Title create
     * @Desc 创建员工信息
     * @Date 2024-06-04 09:58:45.551
     * @Return boolean 创建结果
     */

    public boolean create(StaffDO staff) {
        return staffDao.save(staff);
    }

    public boolean update(StaffDO staff) {
        return staffDao.updateById(staff);
    }

    /**
     * @Title changeAgent
     * @Desc 更换代理
     * @Date 2024-09-13 19:32:01.212
     * @Return boolean 修改结果
     */

    public boolean changeAgent(ChangeBindBO bo) {
        return staffDao.changeAgent(bo);
    }

    /**
     * @param ids 员工ID数组
     * @Title delete
     * @Desc 删除员工信息
     * @Date 2024-06-04 18:23:34.026
     * @Return boolean 删除结果
     */

    public boolean delete(Long... ids) {
        Assert.isTrue(BeanUtils.isNotNull(ids), "删除员工失败");
        return staffDao.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * @Title checkUsernameUnique
     * @Desc 检查账户唯一性
     * @Date 2024-06-03 18:25:40.495
     * @Return boolean 检查结果
     */

    public boolean existsPhone(Long excludeId, String phone) {
        return staffDao.existsPhone(excludeId, phone);
    }

    /**
     * @param phone 手机号码
     * @Title select
     * @Desc 获取员工详情
     * @Date 2024-06-05 11:35:50.589
     * @Return Staff 员工详情
     */
//    public Staff select(String phone) {
//        if (BeanUtils.isNull(phone)) {
//            return null;
//        }
//        StaffParam param = new StaffParam();
//        param.setStaffTel(phone);
//        List<Staff> list = staffMapper.search(param);
//        return BeanUtils.isNull(list) ? null : list.get(0);
//    }

    /**
     * 查询员工详细信息
     *
     * @param id 员工主键
     */
    public StaffVO selectStaffById(Long id) {
        StaffDO staff = staffDao.getById(id);
        if (staff == null)
            return null;
        return StaffConvert.domain2VO(staff, staffSiteDao);
    }

    /**
     * @param param 过滤条件
     * @Title searchTableField
     * @Desc 查询数据库表字段
     * @Date 2024-08-24 09:56:08.065
     * @Return List<String> 匹配结果
     */
    public List<String> searchTableField(StaffFiledDTO param) {
        return staffDao.searchTableField(param);
    }

    public List<StaffDO> listByManagerId(Long managerId) {
        return staffDao.listByManagerId(managerId);
    }

    public List<StaffDO> listByStaffIds(List<Long> staffIds) {
        return staffDao.listByIds(staffIds);
    }

    public List<StaffDO> listByAgentId(Long agentId) {
        return staffDao.listByAgentId(agentId);
    }

    public StaffDO getById(Long id) {
        return staffDao.getById(id);
    }

    public List<StaffDO> listByBelongId(Long belongId) {
        return staffDao.listByBelongId(belongId);
    }

    public boolean updateStaffAccount(StaffAccountModifyBO build) {
        return staffDao.updateStaffAccount(build);
    }

    public StaffDO getByPhone(String phone) {
        return staffDao.getByPhone(phone);
    }

    public List<StaffDO> scopeList() {
        return staffDao.scopeList();
    }

    public boolean updateAccount(BalanceAmountDTO amt) {
        return staffDao.updateAccount(amt);
    }

    public BalanceAmountDTO getAccount(Long accountId) {
        return staffDao.getAccount(accountId);
    }

    public List<Triple<Long, Long, BigDecimal>> listStaffExceed(Long staffId) {
        return staffDao.listStaffExceed(staffId);
    }

    public List<StaffDO> staffPage(BalancePageDTO dto) {
        return staffDao.staffPage(dto);
    }
}

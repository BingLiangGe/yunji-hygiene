package com.yunji.cabinet.service.impl;

import cn.hutool.core.lang.Pair;
import com.yunji.base.bo.ChangeBindBO;
import com.yunji.base.cache.BaseCache;
import com.yunji.cabinet.bo.*;
import com.yunji.cabinet.context.convert.ContainerConvert;
import com.yunji.cabinet.dao.*;
import com.yunji.cabinet.domain.*;
import com.yunji.cabinet.params.SpecificUpgradeCabinetParam;
import com.yunji.cabinet.vo.SpecificUpgradeCabinetVO;
import com.yunji.common.constant.LogicCode;
import com.yunji.common.model.cache.CabinetCacheDTO;
import com.yunji.common.model.domain.SiteDO;
import com.yunji.common.utils.StringUtils;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.storage.dto.StorageFiledDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @version 1.0
 * @Project yunji-hygiene
 * @Package com.yunji.cabinet.service.impl
 * @FileName CabinetServiceImpl.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-04-08 19:50:14
 * @Description 货柜业务接口实现
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * HuaAo				2024-04-08 19:50:14		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@Service
public class ContainerService {
    private static final Logger logs = LoggerFactory.getLogger(ContainerService.class);

    @Resource
    private ICabinetSiteDao cabinetSiteDao;

    @Resource
    private ICabinetDao cabinetDao;

    @Resource
    private ICabinetCellDao cabinetCellDao;

    @Resource
    private IContainerScanDao containerScanDao;

    @Resource
    private IScanProductDao scanProductDao;

    @Resource
    private IScanOrderDao scanOrderDao;


    public boolean saveScanProduct(ScanProductDO scanProduct) {
        return scanProductDao.save(scanProduct);
    }


    public boolean saveOrUpdateScanProduct(ScanProductDO scanProduct) {
        ScanProductDO uniqueOne = scanProductDao.getUniqueOne(scanProduct.getScanCode(), scanProduct.getContainerId(),
                scanProduct.getImei(), scanProduct.getProductId());
        if (uniqueOne != null) {
            uniqueOne.setNum(uniqueOne.getNum() + 1);
            return scanProductDao.updateById(uniqueOne);
        }
        return scanProductDao.save(scanProduct);
    }


    public boolean saveScanOrder(ScanOrderDO scanOrder) {
        return scanOrderDao.save(scanOrder);
    }


    public boolean offlineScanMsg(String scanCode) {
        return scanOrderDao.offlineScanMsg(scanCode);
    }


    public ContainerScanDO getScanMsg(String scanId) {
        return containerScanDao.getById(scanId);
    }


    public boolean saveOrUpdateScanMsg(ContainerScanDO domain) {
        return containerScanDao.saveOrUpdate(domain);
    }


    public List<CabinetBO> searchList(CabinetListQueryBO bo) {
        List<ContainerDO> list = cabinetDao.search(bo);
        return ContainerConvert.domainTOBOList(list);
    }


    public CabinetBO select(Long cabinetId) {
        ContainerDO cabinet = cabinetDao.getById(cabinetId);
        return ContainerConvert.domainTOBO(cabinet);
    }


    public ContainerDO getById(Long cabinetId) {
        return cabinetDao.getById(cabinetId);
    }


    public CabinetBO select(CabinetSelectQueryBo bo) {
        ContainerDO cabinet = cabinetDao.select(bo);
        return ContainerConvert.domainTOBO(cabinet);
    }

    /**
     * @return boolean 新增结果
     * @Title create
     * @Desc 新增货柜
     * @Date 2024-04-08 16:52:16
     * @Param cabinet 货柜信息
     */

    public boolean create(ContainerDO cabinet) {
        return cabinetDao.save(cabinet);
    }

    /**
     * @return boolean 修改结果
     * @Title update
     * @Desc 修改货柜
     * @Date 2024-04-08 16:55:09
     * @Param cabinet 货柜信息
     */

    public boolean update(ContainerDO cabinet) {
        return cabinetDao.updateById(cabinet);
    }

    /**
     * @param
     * @Title changeAgent
     * @Desc 更换代理
     * @Date 2024-09-13 19:32:01.212
     * @Return boolean 修改结果
     */

    public boolean changeAgent(ChangeBindBO bo) {
        return cabinetDao.changeAgent(bo);
    }

    /**
     * @param ids 货柜ID数组
     * @Title delete
     * @Desc 删除货柜信息
     * @Date 2024-06-07 16:38:45.317
     * @Return boolean 删除结果
     */

    public boolean delete(Long... ids) {
        return cabinetDao.removeByIds(Arrays.asList(ids));
    }


    @Transactional(rollbackFor = Exception.class)
    public void batchUpdate(List<ContainerDO> cabinetList, List<ContainerCell> updatedCells) {
        if (!CollectionUtils.isEmpty(cabinetList))
            cabinetDao.updateBatchById(cabinetList);
        if (!CollectionUtils.isEmpty(updatedCells))
            cabinetCellDao.updateBatchById(updatedCells);
    }


    @Transactional(rollbackFor = Exception.class)
    public void deleteAndCreateNew(Long oldContainerId, ContainerDO newContainer, List<ContainerCell> cellList) {
        if (oldContainerId != null) {
            cabinetDao.removeById(oldContainerId);
            cabinetCellDao.deleteByContainerIds(oldContainerId);
            cabinetSiteDao.deleteByContainerIds(oldContainerId);
        }
        if (newContainer != null) {
            cabinetDao.save(newContainer);
            cabinetSiteDao.save(new CabinetSiteDO(newContainer.getContainerId(), newContainer.getSiteId(), LogicCode.NO));
        }
        if (!CollectionUtils.isEmpty(cellList)) {
            cellList.forEach(a -> a.setContainerId(newContainer.getContainerId()));
            cabinetCellDao.saveBatch(cellList);
        }
    }


    @Transactional(rollbackFor = Exception.class)
    public void deleteAndCreateNews(List<Long> oldContainerIds, List<ContainerDO> newContainers) {
        if (!CollectionUtils.isEmpty(oldContainerIds)) {
            cabinetDao.removeBatchByIds(oldContainerIds);
            cabinetCellDao.deleteByContainerIds(oldContainerIds);
            cabinetSiteDao.deleteByContainerIds(oldContainerIds);
        }
        if (!CollectionUtils.isEmpty(newContainers)) {
            cabinetDao.saveBatch(newContainers);
            newContainers.forEach(containerDO -> {
                if (containerDO.getSiteId() != null)
                    cabinetSiteDao.save(new CabinetSiteDO(containerDO.getContainerId(), containerDO.getSiteId(), LogicCode.NO));
            });
            List<ContainerCell> allCells = newContainers.stream()
                    .flatMap(container -> {
                        Long containerId = container.getContainerId();
                        return Optional.ofNullable(container.getCreateList())
                                .orElse(Collections.emptyList())
                                .stream()
                                .peek(cell -> cell.setContainerId(containerId));
                    })
                    .collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(allCells))
                cabinetCellDao.saveBatch(allCells);
        }
    }

    /**
     * @param
     * @Title checkCabinet
     * @Desc 检验货柜是否占用
     * @Date 2024-06-07 16:35:37.390
     * @Return boolean true 不占用 false 占用
     */

    public boolean checkCabinet(CabinetCheckBO bo) {
        return cabinetDao.existsCabinet(bo);
    }

    /**
     * @Title resetCabinet
     * @Desc 重置货柜二维码信息
     * @Date 2024-06-07 16:21:27.659
     * @Return boolean 重置结果
     */

    public boolean resetCabinetQrcode(Long cabinetId) {
        return cabinetDao.resetCabinetQrcode(cabinetId);
    }

    /**
     * @param
     * @Title agentCabinetCount
     * @Desc 代理货柜统计
     * @Date 2024-09-02 11:59:01.290
     * @Return int 统计结果
     */

    public int countCabinet(CabinetCountBO bo) {
        return cabinetDao.countCabinet(bo);
    }

    /**
     * @param param 过滤条件
     * @Title searchTableField
     * @Desc 匹配表字段信息
     * @Date 2024-09-09 11:40:46.462
     * @Return List<String> 匹配结果
     */

    public List<String> searchTableField(StorageFiledDTO param) {
        return cabinetDao.searchTableField(param);
    }


    public List<Long> searchProductIdsBySiteId(Long siteId) {
        List<Long> containerIds = cabinetDao.searchContainerIdsBySiteId(siteId);
        if (BeanUtils.isNull(containerIds)) return new ArrayList<>();
        List<Long> productIds = cabinetCellDao.searchProductIdsByContainerId(containerIds);
        return productIds.stream().distinct().collect(Collectors.toList());
    }


    public SiteDO getSiteByCid(Long containerId) {
        CabinetSiteDO cs = cabinetSiteDao.getCabinetSiteByCid(containerId);
        if (cs != null)
            return BaseCache.getSite(cs.getSiteId());
        return null;
    }


    public Long getBelongIdByContainerId(Long containerId) {
        return cabinetDao.getBelongIdByContainerId(containerId);
    }


    public ContainerDO getByQrcode(String qrCode) {
        return cabinetDao.getByQrcode(qrCode);
    }


    public List<SpecificUpgradeCabinetVO> specificUpgradeCabinetVOList(SpecificUpgradeCabinetParam param) {
        List<ContainerDO> list = cabinetDao.specificUpgradeCabinetVOList(param);
        return ContainerConvert.domainTOSpecificList(list);
    }


    public List<ContainerDO> specificUpgradeCabinetList(SpecificUpgradeCabinetBO bo) {
        return cabinetDao.specificUpgradeCabinetList(bo);
    }


    public boolean containerExistsSiteLocation(List<Long> locationIds) {
        return cabinetDao.containerExistsSiteLocation(locationIds);
    }


    public boolean exist(CabinetSelectQueryBo build) {
        return cabinetDao.existsCabinet(build);
    }


    public CabinetCacheDTO getCacheByImei(String imei) {
        CabinetCacheDTO cache = new CabinetCacheDTO();
        ContainerDO domain = cabinetDao.getByImei(imei);
        if (domain == null) return null;
        BeanUtils.clone(domain, cache);
        return cache;
    }


    public ContainerDO getByCodeOrImei(String code) {
        return cabinetDao.getByCodeOrImei(code);
    }


    public List<Pair<Long, Long>> countOutStockContainer() {
        return cabinetDao.countOutStockContainer();
    }


    public List<Long> getContainerIdsBySiteId(Long siteId) {
        return cabinetDao.getContainerIdsBySiteId(siteId);
    }


    public boolean isRepeatName(String containerName, Long containerId) {
        return cabinetDao.isRepeatName(containerName, containerId);
    }


    public String getImeiByQrcode(String qrcode) {
        return cabinetDao.getImeiByQrcode(qrcode);
    }


    public String getImeiById(Long id) {
        return cabinetDao.getImeiById(id);
    }


    public List<ContainerDO> search(CabinetListQueryBO bo) {
        return cabinetDao.search(bo);
    }

    public List<Long> selectOSContainerBySiteId(Long siteId) {
        return cabinetDao.selectOSContainerBySiteId(siteId);
    }

    /**
     * 两个参数：旧码→查柜子→CAS 更新为新码
     * 未命中/占用/无效均抛异常，由全局异常处理成 failure 返回
     */
    @Transactional(rollbackFor = Exception.class)
    public void replaceByCode(String oldQrcode, String newQrcode) {
        if (StringUtils.equals(oldQrcode, newQrcode)) {
            // 同码视为无变更，直接返回
            return;
        }
        // 1) 旧码查柜子
        ContainerDO cabinet = cabinetDao.getByQrcode(oldQrcode);
        if (cabinet == null || cabinet.getContainerId() == null) {
            throw new IllegalArgumentException("旧码无效或未绑定任何货柜");
        }
        Long containerId = cabinet.getContainerId();

        // 2)（可选）新码占用校验（若库表有 uk_qrcode，可删此显式检查，转为捕获唯一约束异常）
        ContainerDO occupied = cabinetDao.getByQrcode(newQrcode);
        if (occupied != null && !occupied.getContainerId().equals(containerId)) {
            throw new IllegalStateException("新二维码已被其它货柜占用");
        }

        // 3) CAS 更新：按 ID + 旧码 替换为新码
        boolean ok = cabinetDao.updateQrcodeByContainerAndOldCode(containerId, oldQrcode, newQrcode);
        if (!ok) {
            // 可能：旧码已被改、逻辑删除、并发未命中
            throw new IllegalStateException("更换失败：旧码与当前绑定不一致或柜子状态异常");
        }
    }

    public ContainerDO getByImei(String imei) {
        return cabinetDao.getByImei(imei);
    }

    public void updateScanUserByCodeIfGuest(String scanCode, Long userId, String phone, String scanUserName) {
        cabinetDao.updateScanUserByCodeIfGuest(scanCode, userId, phone, scanUserName);
    }
}

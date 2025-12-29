package com.yunji.cabinet.service.impl;

import com.yunji.cabinet.bo.CabinetCellListQueryBO;
import com.yunji.cabinet.bo.CabinetCellSelectQueryBO;
import com.yunji.cabinet.bo.CabinetCellUpdateBO;
import com.yunji.cabinet.dao.ICabinetCellDao;
import com.yunji.cabinet.domain.ContainerCell;
import com.yunji.cabinet.dto.ContainerLimitDTO;
import com.yunji.cabinet.vo.CellProductCountVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @version 1.0
 * @Project yunji-hygiene
 * @Package com.yunji.cabinet.service.impl
 * @FileName CabinetCellServiceImpl.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-04-08 20:55:37
 * @Description 货柜格子接口实现
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * HuaAo				2024-04-08 20:55:37		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@Service
public class ContainerCellService {
    @Resource
    private ICabinetCellDao cabinetCellDao;

    public boolean create(ContainerCell cell) {
        return cabinetCellDao.save(cell);
    }

    public boolean create(List<ContainerCell> cells) {
        return cabinetCellDao.saveBatch(cells);
    }

    public boolean update(CabinetCellUpdateBO bo) {
        return cabinetCellDao.update(bo);
    }

    public void update(ContainerCell cell) {
        cabinetCellDao.updateById(cell);
    }

    public boolean deleteByContainerIds(Long... ids) {
        return cabinetCellDao.deleteByContainerIds(ids);
    }

    public List<ContainerCell> searchCountCell(CabinetCellListQueryBO bo) {
        return cabinetCellDao.searchCountCell(bo);
    }


    public ContainerCell select(CabinetCellSelectQueryBO bo) {
        return cabinetCellDao.select(bo);
    }

    public List<ContainerCell> search(CabinetCellListQueryBO bo) {
        return cabinetCellDao.search(bo);
    }

    public void saveBatch(List<ContainerCell> createList) {
        cabinetCellDao.saveBatch(createList);
    }

    public List<ContainerCell> getCellListCache(Long containerId) {
        return cabinetCellDao.listByContainerId(containerId);
    }

    public boolean isApplyProductLimit(ContainerLimitDTO limitDTO) {
        return cabinetCellDao.isApplyProductLimit(limitDTO);
    }

    public ContainerCell getCell(Long containerId, Integer ordinal) {
        return cabinetCellDao.getCell(containerId, ordinal);
    }

    public List<CellProductCountVO> countCellProduct(Long belongId) {
        return cabinetCellDao.countCellProduct(belongId);
    }

    public List<ContainerCell> searchByContainerId(Long containerId) {
        return cabinetCellDao.searchByContainerId(containerId);
    }
}

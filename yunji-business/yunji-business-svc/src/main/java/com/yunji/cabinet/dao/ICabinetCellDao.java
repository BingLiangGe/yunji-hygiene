package com.yunji.cabinet.dao;

import com.yunji.cabinet.bo.CabinetCellListQueryBO;
import com.yunji.cabinet.bo.CabinetCellSelectQueryBO;
import com.yunji.cabinet.bo.CabinetCellUpdateBO;
import com.yunji.cabinet.domain.ContainerCell;
import com.yunji.cabinet.dto.ContainerLimitDTO;
import com.yunji.cabinet.vo.CellProductCountVO;
import com.yunji.common.base.IBaseDao;

import java.util.List;

public interface ICabinetCellDao extends IBaseDao<ContainerCell> {
    boolean deleteByContainerIds(Long... ids);

    boolean deleteByContainerIds(List<Long> ids);

    List<ContainerCell> searchCountCell(CabinetCellListQueryBO bo);

    List<CellProductCountVO> countCellProduct(Long belongId);

    List<ContainerCell> searchByContainerId(Long containerId);

    boolean update(CabinetCellUpdateBO bo);

    ContainerCell select(CabinetCellSelectQueryBO bo);

    List<ContainerCell> search(CabinetCellListQueryBO bo);

    List<Long> searchProductIdsByContainerId(List<Long> containerIds);

    List<ContainerCell> listByContainerId(Long containerId);

    // void updateByCidAndOrdinal(List<ContainerCell> updatedCell);

    boolean isApplyProductLimit(ContainerLimitDTO limitDTO);

    ContainerCell getCell(Long containerId, Integer ordinal);
}

package com.yunji.cabinet.provide;

import com.yunji.base.bo.ChangeBindBO;
import com.yunji.cabinet.bo.CabinetBO;
import com.yunji.cabinet.bo.CabinetListQueryBO;
import com.yunji.cabinet.bo.CabinetSelectQueryBo;
import com.yunji.cabinet.domain.ContainerCell;
import com.yunji.cabinet.domain.ContainerDO;
import com.yunji.cabinet.service.impl.ContainerCellService;
import com.yunji.cabinet.service.impl.ContainerService;
import com.yunji.cabinet.vo.CellProductCountVO;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.cabinet.provide
 * @Title: CabinetProvide
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-10-26 10:02:22      V1.0        HuaAo       新建类
 */
@Component
public class CabinetProvide {

    @Resource
    ContainerService cabinetService;

    @Resource
    ContainerCellService cabinetCellService;

    public List<CellProductCountVO> countCellProduct(Long belongId) {
        return cabinetCellService.countCellProduct(belongId);
    }

    public List<ContainerCell> getCabinetCellByCabinetId(Long cabinetId) {
        return cabinetCellService.searchByContainerId(cabinetId);
    }

    public CabinetBO selectCabinet(CabinetSelectQueryBo bo) {
        return cabinetService.select(bo);
    }

    public CabinetBO selectCabinet(Long containerId) {
        return cabinetService.select(containerId);
    }


    public void changeCabinetAgent(ChangeBindBO bo) {
        cabinetService.changeAgent(bo);
    }

    public List<CabinetBO> searchList(CabinetListQueryBO bo) {
        return cabinetService.searchList(bo);
    }

    public ContainerDO getCabinetByQrcode(String qrCode) {
        return cabinetService.getByQrcode(qrCode);
    }

    public boolean containerExistsSiteLocation(List<Long> locationIds) {
        return cabinetService.containerExistsSiteLocation(locationIds);
    }
}
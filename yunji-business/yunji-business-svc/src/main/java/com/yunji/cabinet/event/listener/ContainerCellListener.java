package com.yunji.cabinet.event.listener;

import com.yunji.base.cache.BaseCache;
import com.yunji.base.event.GuavaEventBus;
import com.yunji.cabinet.bo.CabinetCellListQueryBO;
import com.yunji.cabinet.bo.CapacityCeilingBO;
import com.yunji.cabinet.context.calculate.CabinetCalculate;
import com.yunji.cabinet.domain.ContainerCell;
import com.yunji.cabinet.domain.ContainerDO;
import com.yunji.cabinet.dto.ContainerCellDTO;
import com.yunji.cabinet.event.ContainerCellCreateEvent;
import com.yunji.cabinet.event.ContainerCellUpdateEvent;
import com.yunji.cabinet.service.impl.ContainerCellService;
import com.yunji.cabinet.service.impl.ContainerService;
import com.yunji.cabinet.service.impl.DeviceService;
import com.yunji.common.event.SpringEventBus;
import com.yunji.common.event.entity.EventData;
import com.yunji.common.event.notice.LackCargoNoticeEvent;
import com.yunji.common.event.notice.NoCargoNoticeEvent;
import com.yunji.common.model.domain.BelongDO;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.utils.ConvertDataUtil;
import com.yunji.storage.dto.StorageProductDTO;
import com.yunji.storage.event.StorageQuantityEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class ContainerCellListener {
    @Resource
    private ContainerService cabinetService;
    @Resource
    private ContainerCellService cellService;
    @Resource
    private DeviceService deviceService;

    @EventListener
    public void handle(ContainerCellUpdateEvent cEvent) {
        List<ContainerDO> containers = cEvent.getContainers();
        List<ContainerCell> cellUpdateList = Lists.newArrayList();
        List<ContainerDO> cUpdateList = Lists.newArrayList();
        for (ContainerDO event : containers) {
            if (event.getSiteId() != null) {
                BelongDO belong = BaseCache.getBelongBySiteId(event.getSiteId());
                event.setBelongId(belong.getBelongId());
                event.setAgentId(belong.getAgentId());
            }
            if (CollectionUtils.isEmpty(event.getModifyCellList()))
                cUpdateList.add(event);
            else {
                Long containerId = event.getContainerId();
                Map<Integer, ContainerCell> cellMap = ConvertDataUtil.getDataMap(() ->
                        cellService.search(CabinetCellListQueryBO.builder().containerId(containerId).build()), ContainerCell::getOrdinal);
                if (cellMap.isEmpty()) return;
                //  1 只要有一个格子无货   柜子就是无货
                //  2 如果全部都有货  只要有一个缺货  货柜就是缺货
                //  3 如果都有货且不缺货 货柜才是不缺货
                boolean noneCargo = false, lackCargo = false, lackNotice = false;
                int cellStatus;
                Date now = new Date();
                for (ContainerCellDTO modifyCell : event.getModifyCellList()) {
                    Integer ordinal = modifyCell.getOrdinal();
                    if (cellMap.containsKey(ordinal)) {
                        ContainerCell update = new ContainerCell();
                        ContainerCell cell = cellMap.get(ordinal);
                        if (modifyCell.getProductId() != null) {
                            ContainerDO origin = cabinetService.getById(containerId);
                            CapacityCeilingBO ceilingBO = new CapacityCeilingBO(origin.getTypeCode(), modifyCell.getProductId());
                            update.setProductId(modifyCell.getProductId());
                            Integer capacityCeiling = CabinetCalculate.getCapacityCeiling(ceilingBO);
                            update.setCeilingQuantity(capacityCeiling);
                            cell.setCeilingQuantity(capacityCeiling);
                        }
                        int allNums;
                        switch (modifyCell.getCellUpdate()) {
                            case MODIFY:
                                allNums = modifyCell.getProductNums() + cell.getProductQuantity();
                                break;
                            case FILL:
                                allNums = cell.getCeilingQuantity();
                                break;
                            case OVERRIDE:
                                allNums = modifyCell.getProductNums();
                                break;
                            case ORIGIN:
                                allNums = cell.getProductQuantity();
                                break;
                            default: //  case EMPTY:
                                allNums = 0;
                        }
                        //int allNums = modifyCell.isEmpty() ? 0 : modifyCell.isFill() ? cell.getCeilingQuantity() : productNums + cell.getProductQuantity();
                        update.setCellId(cell.getCellId());
                        update.setProductQuantity(allNums);
                        boolean lack = allNums > 0 && allNums < cell.getCeilingQuantity();
                        boolean lackMessage = allNums > 0 && (allNums < cell.getCeilingQuantity() * 0.25);
                        boolean none = allNums == 0; //==0就是无货
                        update.setStatus(none ? 0 : lack ? 2 : 1);
                        update.setStatusUpdateTime(!cell.getStatus().equals(update.getStatus()) ? now : null);
                        cellUpdateList.add(update);
                        noneCargo = !noneCargo && none; //只要有一个无货
                        lackCargo = !lackCargo && lack; //只要有一个缺货
                        lackNotice = !lackNotice && lackMessage; //只要有一个缺货通知
                        cell.setStatusUpdateTime(update.getStatusUpdateTime());
                        cellMap.put(ordinal, cell);// 改变原始格子 更新货柜时间
                    }
                }
                //如果有一个柜子多个格子无货，也有缺货和不缺货的格子——取无货状态中时间最长的那个时间 如果没有无货 就取缺货最长时间
                Date minDate = cellMap.values().stream().map(ContainerCell::getStatusUpdateTime)
                        .filter(Objects::nonNull).min(Comparator.naturalOrder()).orElse(null);
                //0-无货 1-满货  2-缺货
                cellStatus = noneCargo ? 0 : lackCargo ? 2 : 1;
                event.setContainerId(containerId);
                event.setCellStatus(cellStatus);
                event.setCellStatusTime(minDate);
                cUpdateList.add(event);
                if (cellStatus == 0 && cEvent.isSendMessage())
                    GuavaEventBus.post(new NoCargoNoticeEvent(new LoginInfo(), containerId));
                else if (Boolean.TRUE.equals(lackNotice) && cEvent.isSendMessage())
                    GuavaEventBus.post(new LackCargoNoticeEvent(new LoginInfo(), containerId));
            }
        }
        cabinetService.batchUpdate(cUpdateList, cellUpdateList);
    }

    @EventListener
    public void handle(ContainerCellCreateEvent event) {
        List<ContainerDO> createList = event.getCreateList();
        if (event.isEmpty()) {
            Date now = new Date();
            for (ContainerDO create : createList) {
                create.setCellStatus(0);
                create.setCellStatusTime(now);
                List<ContainerCell> cellList = create.getCreateList();
                if (!CollectionUtils.isEmpty(cellList))
                    cellList.forEach(a -> {
                        a.setProductQuantity(0);
                        a.setStatus(0);
                        a.setStatusUpdateTime(now);
                        if (a.getProductId() != null) {
                            CapacityCeilingBO ceilingBO = new CapacityCeilingBO(create.getTypeCode(), a.getProductId());
                            a.setCeilingQuantity(CabinetCalculate.getCapacityCeiling(ceilingBO));
                        }
                    });
            }
        }
        cabinetService.deleteAndCreateNews(event.getOldContainerIds(), createList);
        if (!CollectionUtils.isEmpty(createList))
            deviceService.onlineAndWakeup(createList.stream().map(ContainerDO::getChipImei).collect(Collectors.toList()), true);
        if (event.isEmpty()) {
            for (ContainerDO cabinet : createList) {
                List<StorageProductDTO> stockList = new ArrayList<>();
                for (ContainerCell cell : cabinet.getCreateList()) {
                    StorageProductDTO stock = new StorageProductDTO();
                    stock.setUsableStock(BigDecimal.valueOf(cell.getProductQuantity()));
                    stock.setFrozenStock(BigDecimal.valueOf(cell.getProductQuantity()).negate());
                    stock.setProductId(cell.getProductId());
                    stockList.add(stock);
                }
                SpringEventBus.getInstance().publishAsync(new EventData<>(new StorageQuantityEvent(cabinet.getBelongId(), stockList)));
            }
        }
    }
}

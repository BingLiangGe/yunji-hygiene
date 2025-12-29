package com.yunji.storage.event.listener;

import com.yunji.base.service.BelongService;
import com.yunji.common.constant.LogicCode;
import com.yunji.common.model.cache.ProductCacheDTO;
import com.yunji.common.utils.JsonUtil;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.product.cache.ProductCache;
import com.yunji.storage.bo.StockSelectQueryBO;
import com.yunji.storage.context.StorageRecordsBuilder;
import com.yunji.storage.context.StorageTicketBuilder;
import com.yunji.storage.domain.StockDO;
import com.yunji.storage.domain.StorageRecordsDO;
import com.yunji.storage.domain.StorageTicketDO;
import com.yunji.storage.dto.StockDTO;
import com.yunji.storage.dto.StorageProductDTO;
import com.yunji.storage.event.StockCreateEvent;
import com.yunji.storage.event.StockStatusEvent;
import com.yunji.storage.event.StorageQuantityEvent;
import com.yunji.storage.service.IStockService;
import com.yunji.storage.service.IStorageRecordsService;
import com.yunji.storage.service.IStorageTicketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author : peter-zhu
 * @date : 2025/3/17 17:15
 * @description : TODO
 **/
@Component
@Slf4j
public class StockEventListener {

    @Resource
    protected IStockService stockService;

    @Resource
    protected IStorageRecordsService storageRecordsService;

    @Resource
    protected IStorageTicketService storageTicketService;

    @Resource
    protected BelongService belongService;

    @Transactional(rollbackFor = Exception.class)
    @EventListener
    // 创建单据
    public void handle(StockCreateEvent event) {
        StorageTicketDO ticketDO = StorageTicketBuilder.builder().buildEvent(event).build();
        storageTicketService.create(ticketDO);
        List<StockDTO> detailList = event.getDetailList();
        List<StorageRecordsDO> recordsList = new ArrayList<>();
        for (StockDTO dto : detailList) {
            ProductCacheDTO product = ProductCache.getProduct(dto.getProductId());
            StorageRecordsDO recordsDO = StorageRecordsBuilder.builder().buildTicket(ticketDO).buildQuantity(dto).buildProduct(product).build();
            recordsList.add(recordsDO);
        }
        storageRecordsService.saveBatch(recordsList);
    }

    @Transactional(rollbackFor = Exception.class)
    @EventListener
    // 修改库存单据状态
    public void handle(StockStatusEvent event) {
        Long orderId = event.getBusinessId();
        String businessCode = event.getBusinessCode();
        Integer storageStatus = event.getStorageStatus();
        Integer businessType = event.getBusinessType();
        StorageTicketDO ticketDO = new StorageTicketDO();
        ticketDO.setBusinessType(businessType);
        ticketDO.setBusinessId(orderId);
        ticketDO.setBusinessCode(businessCode);
        ticketDO.setStorageStatus(storageStatus);
        storageTicketService.updateStatus(ticketDO);
    }

    @Transactional(rollbackFor = Exception.class)
    @EventListener
    // 修改库存 与单据无关
    public void handle(StorageQuantityEvent event) {
        List<StorageProductDTO> detailList = event.getDetailList();
        Long belongId = event.getBelongId();
        if (Objects.equals(LogicCode.NO, belongService.selectStockStatus(belongId))) return;
        for (StorageProductDTO dto : detailList) {
            StockDO stockDO = stockService.select(new StockSelectQueryBO(belongId, dto.getProductId()));
            if (BeanUtils.isNotNull(stockDO)) {
                stockDO.setAllStock(dto.getAllStock());
                stockDO.setUsableStock(dto.getUsableStock());
                stockDO.setDisableStock(dto.getDisableStock());
                stockDO.setFrozenStock(dto.getFrozenStock());
                log.info("StockEventListener handle stockDO :{}", JsonUtil.toJsonString(stockDO));
                Assert.isTrue(stockService.updateStock(stockDO), "修改失败");
            } else {
                StockDO stock = new StockDO();
                BeanUtils.clone(dto, stock);
                stock.setBelongId(belongId);
                Assert.isTrue(stockService.create(stock), "新增失败");
            }
        }
    }
}

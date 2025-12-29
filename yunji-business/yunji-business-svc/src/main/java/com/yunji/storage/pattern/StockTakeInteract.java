package com.yunji.storage.pattern;

import com.yunji.common.enums.common.CacheCodeExtend;
import com.yunji.common.enums.common.ErrorEnum;
import com.yunji.common.utils.DecimalUtils;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.storage.bo.StockTakeSelectQueryBO;
import com.yunji.storage.domain.StockDO;
import com.yunji.storage.domain.StockTakeDO;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.math.BigDecimal;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.pattern
 * @Title: StockTakeInteract
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-31 11:57:56      V1.0        HuaAo       新建类
 */
@Component
public class StockTakeInteract extends AbstractStorage {

    @Override
    protected void addStorage(StockDO stock) {
        BigDecimal actualQuantity = stock.get(OPERATE_NUMS);

        logs.info("【处理盘点单库存】新增库存:{}", actualQuantity);

        StockDO update = new StockDO();
        update.setBelongId(stock.getBelongId());
        update.setProductId(stock.getProductId());
        update.setUsableStock(actualQuantity);
        update.setAllStock(actualQuantity);

        Assert.isTrue(stockService.updateStock(update), "入库失败");
    }

    @Override
    protected void subtractStock(StockDO stock) {
        BigDecimal actualQuantity = stock.get(OPERATE_NUMS);

        logs.info("【处理盘点单库存】扣减库存:{}", actualQuantity);

        BigDecimal usableStock = stock.getUsableStock();
        logs.info("【处理盘点单库存】扣减库存前的可用库存:{}", usableStock);

        StockDO update = new StockDO();
        update.setBelongId(stock.getBelongId());
        update.setProductId(stock.getProductId());
        update.setAllStock(actualQuantity.negate());
        update.setUsableStock(actualQuantity.negate());

        Assert.isTrue(!DecimalUtils.more(actualQuantity, usableStock), "可用库存不足");
        Assert.isTrue(stockService.updateStock(update), "出库失败");
    }

    @Override
    protected void backStock(StockDO stock) {
        logs.info("【处理盘点单库存】返还库存:{}", stock);
    }

    @Override
    protected void createBackStock(StockDO stock) {
        logs.info("【盘点库存处理】新增返还库存:{}", stock);
    }

    @Override
    public void updateTicket(Long businessId) {
        logs.info("【改变盘点单状态】盘点单ID:{}", businessId);
    }

    @Override
    public void checkTicket(String businessCode) {
        logs.info("【校验盘点单】盘点单号:{}", businessCode);

        StockTakeDO vo = stockTakeService.select(new StockTakeSelectQueryBO(businessCode));
        Assert.isTrue(BeanUtils.isNotNull(vo), ErrorEnum.BUSINESS_812016.getText());

        redisCache.set(CacheCodeExtend.PARAM_001002.getInfo(), vo.getStocktakeId());
    }
}
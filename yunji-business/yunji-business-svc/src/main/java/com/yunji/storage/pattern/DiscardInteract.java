package com.yunji.storage.pattern;

import com.yunji.common.enums.common.CacheCodeExtend;
import com.yunji.common.enums.common.ErrorEnum;
import com.yunji.common.utils.DecimalUtils;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.storage.bo.DiscardSelectQueryBO;
import com.yunji.storage.domain.DiscardTicketDO;
import com.yunji.storage.domain.StockDO;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.math.BigDecimal;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.pattern
 * @Title: DiscardInteract
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-27 09:17:11      V1.0        HuaAo       新建类
 */
@Component
public class DiscardInteract extends AbstractStorage {

    @Override
    protected void addStorage(StockDO stock) {
        Assert.isTrue(BeanUtils.isNotNull(stock), "该功能未开发");
    }

    @Override
    protected void subtractStock(StockDO stock) {
        BigDecimal actualQuantity = stock.get(OPERATE_NUMS);

        logs.info("【报废库存处理】扣减库存:{}", actualQuantity);

        BigDecimal disableStock = stock.getDisableStock();
        logs.info("【报废库存处理】扣减库存前的不可用库存:{}", disableStock);

        StockDO update = new StockDO();
        update.setBelongId(stock.getBelongId());
        update.setProductId(stock.getProductId());
        update.setAllStock(actualQuantity.negate());
        update.setDisableStock(actualQuantity.negate());

        Assert.isTrue(!DecimalUtils.more(actualQuantity, disableStock), "不可用库存不足");
        Assert.isTrue(stockService.updateStock(update), "出库失败");
    }

    @Override
    protected void backStock(StockDO stock) {
        logs.info("【报废库存处理】返还库存:{}", stock);
    }

    @Override
    protected void createBackStock(StockDO stock) {
        logs.info("【报废库存处理】新增返还库存:{}", stock);
    }

    @Override
    public void updateTicket(Long businessId) {
        logs.info("【报废单状态修改】报废单ID:{}", businessId);
    }

    @Override
    public void checkTicket(String businessCode) {
        logs.info("【检验报废单】报废单单号:{}", businessCode);

        DiscardTicketDO vo = discardTicketService.select(new DiscardSelectQueryBO(businessCode));
        Assert.isTrue(BeanUtils.isNotNull(vo), ErrorEnum.BUSINESS_812016.getText());

        redisCache.set(CacheCodeExtend.PARAM_001002.getInfo(), vo.getDiscardId());
    }


}
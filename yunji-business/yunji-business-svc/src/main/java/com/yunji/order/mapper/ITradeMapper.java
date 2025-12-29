package com.yunji.order.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.yunji.common.annotation.DataScope;
import com.yunji.order.domain.TradeDO;
import com.yunji.order.vo.TradeBasicVO;
import com.yunji.order.vo.TradeVO;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.order.mapper
 * @Title: PaymentOrderMapper
 * @Description: 支付订单数据交互
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-04-10 14:19:58      V1.0        HuaAo       新建类
 */
public interface ITradeMapper extends MPJBaseMapper<TradeDO> {

    @DataScope
    @Select("select distinct account_name from t_trade where account_id not in (1,-1)")
    List<String> getAccountName();


    @DataScope
    @Select({
            "SELECT DISTINCT",
            "  account_type AS accountType,",
            "  account_name AS accountName",
            "FROM t_trade",
            "WHERE account_id NOT IN (1, -1)"
    })
    List<TradeBasicVO> getAccountNameList();
}

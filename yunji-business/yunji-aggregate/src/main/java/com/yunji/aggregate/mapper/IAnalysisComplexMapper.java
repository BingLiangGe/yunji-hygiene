package com.yunji.aggregate.mapper;

import com.yunji.aggregate.model.dto.analysis.StatisticsCommonParam;
import com.yunji.aggregate.model.dto.analysis.TradeCountParam;
import com.yunji.aggregate.model.dto.container.FillCargoParam;
import com.yunji.aggregate.model.dto.stock.StatisticsDataParam;
import com.yunji.aggregate.model.vo.analysis.EarnTrendVO;
import com.yunji.aggregate.model.vo.analysis.FillCargoLocationVO;
import com.yunji.aggregate.model.vo.analysis.SaleTrendVO;
import com.yunji.aggregate.model.vo.container.CabinetCellVO;
import com.yunji.aggregate.model.vo.container.FillCargoContainerVO;
import com.yunji.aggregate.model.vo.container.FillCargoProductVO;
import com.yunji.aggregate.model.vo.product.PricingProductStatisticsVO;
import com.yunji.common.annotation.DataScope;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/16 16:42
 * @description : TODO
 **/
public interface IAnalysisComplexMapper {

    @DataScope
    List<SaleTrendVO> salesStats(StatisticsDataParam param);

    /**
     * 根据param查看成功订单数据
     *
     * @return
     */
    Integer selectCountByTradeParam(@Param("param") TradeCountParam tradeParam);

    Integer countPricingProduct(@Param("param") PricingProductStatisticsVO response);

    /*-------------------------------------------管理端数据统计------------------------------------------*/
    @DataScope
    @Select(" SELECT DATE_FORMAT(tra.create_time,#{p.sqlDateFormat}) AS date,IFNULL(SUM(tra.trade_amount),0) AS earnAmount  FROM t_trade tra " +
            "WHERE tra.api_time >= #{p.startTime}  AND tra.api_time <= #{p.endTime} AND tra.trade_type in (#{earnType},#{refundType}) GROUP BY date ")
    List<EarnTrendVO> countOrderEarns(@Param("earnType") Integer earnType, @Param("refundType") Integer refundType, @Param("p") StatisticsCommonParam p);

    List<EarnTrendVO> earnsStatsByDay(StatisticsDataParam param);

    @DataScope(scopeTables = "t_container")
    List<FillCargoContainerVO> fillCargoContainerList(FillCargoParam cabinetParam);

    List<CabinetCellVO> getCellsById(@Param("cabinetIds") List<Long> cabinetIds);

    @DataScope
    List<FillCargoProductVO> fillCargoProductList(FillCargoParam cabinetParam);

    List<FillCargoContainerVO> searchFillCargoList(FillCargoParam fillCargoParam);

    @DataScope(scopeTables = "tm_site_location")
    List<FillCargoLocationVO> fillCargoLocation(FillCargoParam param);

    List<CabinetCellVO> getLockCabinetCell(@Param("containerIds") List<Long> containerIds);

    @DataScope
    List<Long> getContainerIds(Long belongId);

    @DataScope
    Integer fillCargoCount(FillCargoParam param);

    List<EarnTrendVO> earnsStatsByMonth(StatisticsDataParam param);
}

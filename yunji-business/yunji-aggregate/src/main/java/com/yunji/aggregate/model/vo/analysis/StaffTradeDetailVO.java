package com.yunji.aggregate.model.vo.analysis;

import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.staff.entity.vo
 * @Title: StaffTradeDataDetail
 * @Description: :
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-04-17 18:23:23      V1.0        HuaAo       新建类
 */
@Data
public class StaffTradeDetailVO {

    @ApiModelProperty("总交易额(元)")
    @Excel(name = "总交易额(元)", width = 15)
    private BigDecimal totalPrice;

    @ApiModelProperty("总交易笔数(笔)")
    @Excel(name = "总交易笔数(笔)", width = 15)
    private Integer totalCount;

    @ApiModelProperty("商品交易数据排行榜")
    @Excel(name = "商品交易数据排行榜", width = 15)
    private List<ProductAmtSumVO> productRanking;

    @ApiModelProperty("柱状图数据")
    @Excel(name = "柱状图数据", width = 15)
    private Object[] details;
}
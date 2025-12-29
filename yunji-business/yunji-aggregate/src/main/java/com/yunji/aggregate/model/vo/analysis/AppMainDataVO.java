package com.yunji.aggregate.model.vo.analysis;

import cn.hutool.core.util.NumberUtil;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.yunji.common.convert.DecimalLeftTwo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author : peter-zhu
 * @date : 2025/6/24 16:15
 * @description : TODO
 **/
@Data
public class AppMainDataVO {
    @ApiModelProperty("今日销售额")
    @JsonSerialize(using = DecimalLeftTwo.class)
    private BigDecimal orderAmount = BigDecimal.ZERO;

    @ApiModelProperty("今日收益")
    @JsonSerialize(using = DecimalLeftTwo.class)
    private BigDecimal earnAmount = BigDecimal.ZERO;

    @ApiModelProperty("本月收益")
    @JsonSerialize(using = DecimalLeftTwo.class)
    private BigDecimal monthEarnAmount = BigDecimal.ZERO;

    @ApiModelProperty("订单笔数")
    private Integer orderTotal = 0;

    @ApiModelProperty("本月订单笔数")
    private Integer monthOrderTotal = 0;

    @ApiModelProperty("商品销量")
    private Integer productTotal = 0;

    @ApiModelProperty("售后笔数")
    private Integer orderRefund = 0;

    @ApiModelProperty("网点数")
    private Integer siteTotal = 0;

    @ApiModelProperty("点位数")
    private Integer locationTotal = 0;

    @ApiModelProperty("员工数")
    private Integer staffTotal = 0;

    @ApiModelProperty("货柜总数")
    private Integer total = 0;

    @ApiModelProperty("在线")
    private Integer onlineTotal = 0;

    @ApiModelProperty("离线")
    private Integer offlineTotal = 0;

    @ApiModelProperty("缺货")
    private Integer lackTotal = 0;

    @ApiModelProperty("不缺货")
    private Integer noLackTotal = 0;

    @ApiModelProperty("无货")
    private Integer noneTotal = 0;

    @ApiModelProperty("低电")
    private Integer lowBattleTotal = 0;

    @ApiModelProperty("异常")
    private Integer errorTotal = 0;

    public static int getCent(Integer a, Integer b) {
        return NumberUtil.div(a, b, 2).multiply(new BigDecimal(100)).intValue();
    }

    public int getOnlineCent() {
        if (getTotal() == 0) return 0;
        return getCent(getOnlineTotal(), getTotal());
    }

    public int getOfflineCent() {
        if (getTotal() == 0) return 0;
        return getCent(getOfflineTotal(), getTotal());
    }

    public int getLowBattleCent() {
        if (getTotal() == 0) return 0;
        return getCent(getLowBattleTotal(), getTotal());
    }

    public int getLackCent() {
        if (getTotal() == 0) return 0;
        return getCent(getLackTotal(), getTotal());
    }

    public int getNoneCent() {
        if (getTotal() == 0) return 0;
        return getCent(getNoneTotal(), getTotal());
    }

    public int getNoLackCent() {
        if (getTotal() == 0) return 0;
        return getCent(getNoLackTotal(), getTotal());
    }

    public int getErrorCent() {
        if (getTotal() == 0) return 0;
        return getCent(getErrorTotal(), getTotal());
    }
}

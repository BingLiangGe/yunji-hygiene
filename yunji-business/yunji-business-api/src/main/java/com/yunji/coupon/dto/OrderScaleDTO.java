package com.yunji.coupon.dto;

import com.yunji.common.enums.common.UserType;
import com.yunji.common.model.domain.AgentDO;
import com.yunji.common.model.domain.SiteDO;
import com.yunji.common.model.domain.StaffDO;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author : peter-zhu
 * @date : 2025/3/21 14:55
 * @description : TODO
 **/
@ToString
@Data
public class OrderScaleDTO {
    private Integer agentMode;
    private Integer tradeType;
    private Integer scaleType;
    private BigDecimal amt;
    private BigDecimal scale;
    private Long accountId;
    private String accountType;
    private String accountName;
    private String accountTel;
    private Long belongId;
    private Long userId;

    public OrderScaleDTO(Integer agentMode, Integer tradeType, Integer scaleType, BigDecimal scale, BigDecimal amt) {
        this.agentMode = agentMode;
        this.tradeType = tradeType;
        this.amt = amt;
        this.scale = scale;
        this.scaleType = scaleType;
        this.userId = 1L;
        this.belongId = 1L;
        this.accountId = 1L;
    }

    public OrderScaleDTO(Integer agentMode, Integer tradeType, Integer scaleType, BigDecimal scale, BigDecimal amt, AgentDO agent, Long userId) {
        this.agentMode = agentMode;
        this.tradeType = tradeType;
        this.amt = amt;
        this.scale = scale;
        this.scaleType = scaleType;
        this.accountId = agent.getBelongId();
        this.accountType = UserType.AGENT.getCode();
        this.accountName = agent.getAgentName();
        this.accountTel = agent.getAgentTel();
        this.belongId = agent.getBelongId();
        this.userId = userId;
    }

    public OrderScaleDTO(Integer agentMode, Integer tradeType, Integer scaleType, BigDecimal scale, BigDecimal amt, SiteDO site, Long userId) {
        this.agentMode = agentMode;
        this.tradeType = tradeType;
        this.amt = amt;
        this.scale = scale;
        this.scaleType = scaleType;
        this.accountId = site.getBelongId();
        this.accountType = UserType.SITE.getCode();
        this.accountName = site.getSiteName();
        this.accountTel = site.getSiteTel();
        this.belongId = site.getBelongId();
        this.userId = userId;
    }

    public OrderScaleDTO(Integer agentMode, Integer tradeType, Integer scaleType, BigDecimal scale, BigDecimal amt, StaffDO staffDO) {
        this.agentMode = agentMode;
        this.tradeType = tradeType;
        this.amt = amt;
        this.scale = scale;
        this.scaleType = scaleType;
        this.accountId = staffDO.getId();
        this.accountType = UserType.STAFF.getCode();
        this.accountName = staffDO.getStaffName();
        this.accountTel = staffDO.getStaffId();
        this.belongId = staffDO.getBelongId();
        this.userId = staffDO.getId();
    }

}

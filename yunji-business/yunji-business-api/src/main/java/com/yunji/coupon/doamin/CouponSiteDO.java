package com.yunji.coupon.doamin;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.base.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : peter-zhu
 * @date : 2024/10/24 10:59
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("tr_cp_coupon_site")
public class CouponSiteDO extends BaseDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long couponTmplId;
    private Long agentId;
    private Long agentBelongId;
    private String agentName;
    private Long agentUserId;
    private Long siteId;
    private Long siteBelongId;
    private String siteName;
    private Integer siteScopeType;
}

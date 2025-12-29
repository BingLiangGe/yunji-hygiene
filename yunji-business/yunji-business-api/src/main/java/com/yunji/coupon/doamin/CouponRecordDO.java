package com.yunji.coupon.doamin;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.base.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * @author : peter-zhu
 * @date : 2024/10/28 20:20
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("tl_cp_coupon_record")
public class CouponRecordDO extends BaseDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long orderId;
    private String orderCode;
    private String couponRecordType;
    private Long couponId;
    private BigDecimal couponAmt;
}

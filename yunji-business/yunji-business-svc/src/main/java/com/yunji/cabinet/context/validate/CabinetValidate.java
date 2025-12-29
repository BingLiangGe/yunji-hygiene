package com.yunji.cabinet.context.validate;

import com.yunji.base.cache.BaseCache;
import com.yunji.common.constant.HTTPStatus;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.model.domain.BelongDO;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.system.context.SystemContext;
import org.springframework.util.Assert;

public class CabinetValidate {

    public static void checkStaffAuth(Long staffSiteId, Long cabinetSiteId) {
        if (!staffSiteId.equals(cabinetSiteId)) {
            throw new ServiceException("您没有权限打开此柜子");
        }
    }

    public static void checkAuthority(Long siteId, Long agentId) {
        Long belongId = SystemContext.getBelongId();
        Assert.isTrue(BeanUtils.isNotNull(belongId), "请先登录");
        // 判断员工是否能打开对应的货柜
        BelongDO belong = BaseCache.getBelong(belongId);
        if (!siteId.equals(belong.getSiteId()) && !agentId.equals(belong.getAgentId())) {
            throw new ServiceException(HTTPStatus.FORBIDDEN, "您没有权限打开此柜子");
        }
    }

    public static void checkCabinetBind(Long agentId) {
        ServiceException.throwException(agentId == null, HTTPStatus.PAYMENT_REQUIRED, "当前货柜未绑定");
    }

}

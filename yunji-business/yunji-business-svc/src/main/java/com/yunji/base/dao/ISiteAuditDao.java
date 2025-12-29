package com.yunji.base.dao;

import com.yunji.base.domain.SiteAuditDO;
import com.yunji.base.params.SiteAuditParam;
import com.yunji.common.base.IBaseDao;
import com.yunji.common.base.IModifyStatusBaseBO;

import java.util.List;

public interface ISiteAuditDao extends IBaseDao<SiteAuditDO> {
    boolean checkUniqueAudit(String siteTel);

    List<SiteAuditDO> search(SiteAuditParam dto);

    boolean modifyStatus(IModifyStatusBaseBO<Long> iModifyStatusBaseBO);
}

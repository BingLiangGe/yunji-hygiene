package com.yunji.cabinet.dao.impl;

import com.yunji.cabinet.dao.IBindCodeLogsDao;
import com.yunji.cabinet.domain.BindCodeLogsDO;
import com.yunji.cabinet.mapper.BindCodeLogsMapper;
import com.yunji.common.base.BaseDaoImpl;
import org.springframework.stereotype.Repository;

@Repository
public class BindCodeLogsDaoImpl extends BaseDaoImpl<BindCodeLogsMapper, BindCodeLogsDO> implements IBindCodeLogsDao {
}

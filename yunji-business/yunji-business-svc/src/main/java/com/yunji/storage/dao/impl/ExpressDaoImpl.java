package com.yunji.storage.dao.impl;

import com.yunji.common.base.BaseDaoImpl;
import com.yunji.storage.dao.IExpressDao;
import com.yunji.storage.domain.ExpressDO;
import com.yunji.storage.mapper.ExpressMapper;
import org.springframework.stereotype.Repository;

@Repository
public class ExpressDaoImpl extends BaseDaoImpl<ExpressMapper, ExpressDO> implements IExpressDao {
}

package com.yunji.cabinet.dao.impl;

import com.yunji.cabinet.dao.ITakeDeliveryDao;
import com.yunji.cabinet.domain.TakeDeliveryDO;
import com.yunji.cabinet.mapper.ITakeDeliveryMapper;
import com.yunji.cabinet.params.RecordParam;
import com.yunji.cabinet.vo.TakeDeliveryVO;
import com.yunji.common.annotation.DataScope;
import com.yunji.common.base.BaseDaoImpl;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TakeDeliveryDaoImpl extends BaseDaoImpl<ITakeDeliveryMapper, TakeDeliveryDO> implements ITakeDeliveryDao {
    @DataScope
    @Override
    public List<TakeDeliveryVO> searchPageList(RecordParam param) {
        return baseMapper.searchPageList(param);
    }
}

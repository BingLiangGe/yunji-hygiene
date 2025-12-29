package com.yunji.storage.context;

import com.yunji.base.cache.BaseCache;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.storage.domain.DiscardTicketDO;
import com.yunji.storage.vo.DiscardTicketVO;

import java.util.ArrayList;
import java.util.List;

public class DiscardTicketConvert {
    public static List<DiscardTicketVO> domainToVO(List<DiscardTicketDO> list) {
        List<DiscardTicketVO> voList = new ArrayList<>();
        list.forEach(item -> voList.add(domainToVO(item)));
        return voList;
    }

    public static DiscardTicketVO domainToVO(DiscardTicketDO ticket) {
        DiscardTicketVO vo = new DiscardTicketVO();
        BeanUtils.clone(ticket, vo);
        vo.setBelongName(BaseCache.getBelongName(vo.getBelongId()));
        vo.setOutBelongName(BaseCache.getBelongName(vo.getOutBelongId()));
        return vo;
    }
}

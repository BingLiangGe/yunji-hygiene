package com.yunji.base.dao;

import com.yunji.base.domain.AllianceDO;
import com.yunji.base.dto.AllianceStatusDTO;
import com.yunji.base.vo.AllianceDTO;
import com.yunji.common.base.IBaseDao;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/10 14:36
 * @description : TODO
 **/
public interface IAllianceDao extends IBaseDao<AllianceDO> {
    List<AllianceDTO> alliancePageList(AllianceDTO alliance);

    Long selectAllianceByMemberId(Long memberId);

    List<String> searchTableFiled(AllianceDTO dto);

    void checkEnter(AllianceStatusDTO dto);
}

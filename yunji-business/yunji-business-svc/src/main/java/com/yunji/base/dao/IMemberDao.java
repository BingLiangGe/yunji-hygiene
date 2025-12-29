package com.yunji.base.dao;

import com.yunji.common.base.IBaseDao;
import com.yunji.common.model.bo.MemberQueryBO;
import com.yunji.common.model.domain.MemberDO;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/11 13:37
 * @description : TODO
 **/
public interface IMemberDao extends IBaseDao<MemberDO> {
    MemberDO searchMember(MemberQueryBO build);

    List<String> searchTableField(MemberQueryBO param);

    boolean updateOpenId(String phone, String openId);
}

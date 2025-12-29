package com.yunji.base.dao;

import com.yunji.base.domain.ShortCutMenuDO;
import com.yunji.base.vo.ShortCutVO;
import com.yunji.common.base.IBaseDao;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/12 11:14
 * @description : TODO
 **/
public interface IShortCutDao extends IBaseDao<ShortCutMenuDO> {
    List<ShortCutVO> listByUserId(Long userId, Integer status);

    boolean updateByMenuIdAndUserId(Long menuId, Long userId);
}

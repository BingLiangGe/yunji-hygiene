package com.yunji.system.dao;

import com.yunji.common.model.domain.SysMenuDO;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/11/12 20:00
 * @description : TODO
 **/
public interface ISysMenuDao {
    List<SysMenuDO> getSysMenuById(String requestUri, String requestType);
}

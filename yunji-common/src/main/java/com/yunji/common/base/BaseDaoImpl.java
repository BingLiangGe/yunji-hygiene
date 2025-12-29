package com.yunji.common.base;


import com.github.yulichang.base.MPJBaseMapper;
import com.github.yulichang.base.MPJBaseServiceImpl;

/**
 * @author : peter-zhu
 * @date : 2024/10/19 17:06
 * @description : TODO
 **/
public class BaseDaoImpl<M extends MPJBaseMapper<T>, T> extends MPJBaseServiceImpl<M, T> implements IBaseDao<T> {

}

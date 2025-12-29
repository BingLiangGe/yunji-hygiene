package com.yunji.common.base;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/19 09:29
 * @description : TODO
 **/
public interface IModifyStatusBaseBO<T> {
    T getId();

    Integer getNewStatus();

    List<Integer> getOldStatus();
}

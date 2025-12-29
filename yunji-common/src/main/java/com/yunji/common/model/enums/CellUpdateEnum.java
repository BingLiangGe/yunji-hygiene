package com.yunji.common.model.enums;

/**
 * @author : peter-zhu
 * @date : 2025/8/11 13:50
 * @description : TODO
 **/
public enum CellUpdateEnum {
    MODIFY,//修改数量  +-数量  默认
    EMPTY,//清空数量
    FILL,//满货数量
    OVERRIDE,//重写数量
    ORIGIN //数量保持不变
}

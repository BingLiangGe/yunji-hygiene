package com.yunji.common.annotation;

import lombok.Data;

/**
 * @author : peter-zhu
 * @date : 2024/11/25 14:55
 * @description : TODO
 **/
@Data
public class DataScopeThread {
    private int deep;
    private String[] permissionTypes;
    private boolean children;
    private String[] excludeTables;
    private String[] scopeTables;
}

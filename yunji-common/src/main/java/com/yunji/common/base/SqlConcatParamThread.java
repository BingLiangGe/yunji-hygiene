package com.yunji.common.base;

import com.yunji.common.annotation.DataScopeThread;
import com.yunji.common.enums.common.PermissionTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/9 11:06
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class SqlConcatParamThread extends DataScopeThread {
    private Object param;
    private List<PermissionTypeEnum> permissionTypeList;
}

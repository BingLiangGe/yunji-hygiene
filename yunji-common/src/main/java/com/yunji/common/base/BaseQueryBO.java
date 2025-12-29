package com.yunji.common.base;

import lombok.Data;
import lombok.experimental.SuperBuilder;

/**
 * @author : peter-zhu
 * @date : 2024/12/11 14:10
 * @description : TODO
 **/
@SuperBuilder
@Data
public class BaseQueryBO {
    private String searchFiled;
}

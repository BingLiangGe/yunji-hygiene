package com.yunji.common.model.bo;

import com.yunji.common.base.BaseQueryBO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

/**
 * @author : peter-zhu
 * @date : 2024/12/11 13:44
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
public class MemberQueryBO extends BaseQueryBO {
    private String name;
    private String phone;
    private String openId;
}

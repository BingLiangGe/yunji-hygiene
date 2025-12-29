package com.yunji.base.params;

import com.yunji.common.model.domain.MemberDO;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.params
 * @Title: MemberParam
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-01 14:33:17      V1.0        HuaAo       新建类
 */

public class MemberParam extends MemberDO {

    private static final long serialVersionUID = -8706821007288922490L;

    @ApiModelProperty("搜索字段")
    private String searchFiled;

    public String getSearchFiled() {
        return searchFiled;
    }

    public void setSearchFiled(String searchFiled) {
        this.searchFiled = searchFiled;
    }
}
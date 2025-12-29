package com.yunji.base.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.annotation.Excel;
import com.yunji.common.base.BaseDelFlagDO;
import lombok.Data;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.message.domain
 * @Title: Suggert
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-10-30 18:10:22      V1.0        HuaAo       新建类
 */
@Data
@TableName("tt_suggest")
public class SuggestDO extends BaseDelFlagDO {

    @TableId(type = IdType.AUTO)
    private Long suggestId;

    @Excel(name = "用户昵称", width = 10)
    private String userName;

    @Excel(name = "用户手机号", width = 15)
    private String phoneNumber;

    @Excel(name = "反馈建议", width = 20)
    private String content;

    private Long userId;

    private String userType;

    private Integer readStatus;

    private String remarks;

}
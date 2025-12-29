package com.yunji.common.model.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("tl_text_record")
public class TextRecordDO {

    @TableId(type = IdType.AUTO)
    private Long textId;
    private Integer textType;
    private String textTitle;
    private String textContent;
    private Long creator;
    private String createBy;
    private Date createTime;
    private Long updater;
    private String updateBy;
    private Date updateTime;

}

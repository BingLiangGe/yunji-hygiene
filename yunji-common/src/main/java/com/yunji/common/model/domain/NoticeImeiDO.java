package com.yunji.common.model.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.base.BaseDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@TableName("tl_notice_imei")
public class NoticeImeiDO extends BaseDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Integer noticeType;
    private String imei;
    @ApiModelProperty("是否消费 0-否 1-是")
    private Integer isConsume;

    public NoticeImeiDO() {
    }

    public NoticeImeiDO(String imei, Integer noticeType, Integer isConsume) {
        this.imei = imei;
        this.noticeType = noticeType;
        this.isConsume = isConsume;
    }
}

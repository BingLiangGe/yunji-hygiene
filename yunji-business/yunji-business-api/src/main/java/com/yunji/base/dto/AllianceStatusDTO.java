package com.yunji.base.dto;

import com.yunji.common.utils.TimeUtils;
import com.yunji.system.context.SystemContext;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
public class AllianceStatusDTO {

    @NotNull
    private Integer id;
    @NotNull
    private Integer allianceStatus;

    private Date enterTime;
    private String checkName;
    private Date checkTime;

    public String getCheckName() {
        if (allianceStatus == 0) {
            return null;
        }
        return SystemContext.getUsername();
    }

    public Date getEnterTime() {
        if (allianceStatus == 0) {
            return null;
        }
        return TimeUtils.getNowDate();
    }

    public Date getCheckTime() {
        if (allianceStatus == 0) {
            return null;
        }
        return TimeUtils.getNowDate();
    }
}

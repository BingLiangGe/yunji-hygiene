package com.yunji.base.bo;

import lombok.Builder;
import lombok.Data;

/**
 * @author : peter-zhu
 * @date : 2024/12/13 16:21
 * @description : TODO
 **/
@Data
@Builder
public class ChangeBindBO {
    private Long belongId;
    private Long agentId;
    private Long siteId;
    private String agentName;
}

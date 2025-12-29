package com.yunji.base.dto;

import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.dto
 * @Title: ChangeBindDTO
 * @Description: TODO:
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-07-16 14:49:58      V1.0        HuaAo       新建类
 */
@Data
public class ChangeBindDTO implements Serializable {

    private static final long serialVersionUID = -5939017704602801219L;

    private final Map<String, Object> map = new ConcurrentHashMap<>();

    @ApiModelProperty(value = "代理商ID", required = true)
    @Excel(name = "代理商ID", width = 15)
    private Long agentId;

    @ApiModelProperty(value = "旧代理商ID")
    @Excel(name = "旧代理商ID", width = 15)
    private Long previousAgentId;

    @ApiModelProperty(name = "网点ID", required = true)
    @Excel(name = "网点ID", width = 15)
    private Long siteId;

//    @ApiModelProperty("经理用户ID")
//    @Excel(name = "经理用户ID", width = 15)
//    private Long managerId;

    @ApiModelProperty(name = "分润类型", required = true)
    @Excel(name = "分润类型", width = 15)
    private Integer scaleType;

    @ApiModelProperty(name = "分润比例", required = true)
    @Excel(name = "分润比例", width = 15)
    private BigDecimal scale;

    @ApiModelProperty("网点所属ID")
    private Long belongId;

    @ApiModelProperty("代理所属ID")
    private Long parentId;

    public void set(String k, Object v) {
        if (k == null || v == null) {
            return;
        }
        map.putIfAbsent(k, v);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String k) {
        if (!map.containsKey(k)) {
            return null;
        }
        return (T) map.get(k);
    }
}
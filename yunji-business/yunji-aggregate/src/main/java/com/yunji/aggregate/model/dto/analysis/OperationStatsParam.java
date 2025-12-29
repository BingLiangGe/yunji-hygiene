package com.yunji.aggregate.model.dto.analysis;

import com.yunji.system.context.SystemCache;
import lombok.Data;

import lombok.Data;

@Data
public class OperationStatsParam extends StatisticsCommonParam {

    /**
     * 统计口径：N 天未扫码算流失
     * 这里由“构造 param 的代码”设置（例如内部任务/接口层/调用方）
     * 注意：不要用 getIgnoreTime() 覆盖它！
     */
    private String ignoreTime;

    /**
     * 可选：配置兜底（如果你想保留系统默认口径）
     */
    public String getIgnoreTimeFromConfig() {
        return SystemCache.getConfigValue("sys.analysis.ignoreTime");
    }

    /**
     * 最终给 SQL 使用的天数
     * 规则：
     * 1) 优先用 param.ignoreTime 字段（调用方设置的）
     * 2) 字段为空/非法 -> （可选）用系统配置兜底
     * 3) 仍为空/非法 -> 兜底/抛错
     */
    public Integer getIgnoreDays() {
        // 1) 直接从参数字段取（核心点）
        Integer fromParamField = parsePositiveInt(this.ignoreTime);
        if (fromParamField != null) {
            return fromParamField;
        }

        // 2) 可选：系统配置兜底（你不需要就删掉这段）
        Integer fromConfig = parsePositiveInt(getIgnoreTimeFromConfig());
        if (fromConfig != null) {
            return fromConfig;
        }

        // 3) 最后策略：不想固定就抛错；想要稳定就给默认值
        // 推荐：抛错（避免口径悄悄变化）
        throw new IllegalArgumentException("ignoreTime 为空或非法，且 sys.analysis.ignoreTime 未配置或非法");

        // 或者：return 180;
    }

    private Integer parsePositiveInt(String v) {
        if (v == null) {
            return null;
        }
        v = v.trim();
        if (v.isEmpty()) {
            return null;
        }
        try {
            int n = Integer.parseInt(v);
            return n > 0 ? n : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

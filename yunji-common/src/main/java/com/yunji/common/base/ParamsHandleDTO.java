package com.yunji.common.base;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.beans.BeanUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author : peter-zhu
 * @date : 2024/12/25 09:51
 * @description : TODO
 **/
public interface ParamsHandleDTO {
    /**
     * 请求参数
     */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @TableField(exist = false)
    Map<String, Object> params = new HashMap<>();

    default Map<String, Object> get() {
        // 使用复制对象,防止直接修改map
        Map<String, Object> map = new HashMap<>();
        BeanUtils.copyProperties(this.params, map);
        return map;
    }

    @SuppressWarnings("unchecked")
    default <T> T get(String k) {
        if (!params.containsKey(k)) {
            return null;
        }
        return (T) params.get(k);
    }

    default void set(String k, Object v) {
        if (k == null || v == null) {
            return;
        }
        params.put(k, v);
    }
}

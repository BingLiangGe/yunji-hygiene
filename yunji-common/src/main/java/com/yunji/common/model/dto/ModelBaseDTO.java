package com.yunji.common.model.dto;

import lombok.Data;

/**
 * @author : peter-zhu
 * @date : 2025/6/20 17:35
 * @description : 为了迎合json  专门生成的一个基础DTO
 **/
@Data
public class ModelBaseDTO {
    private long id;
    private int num;

    public ModelBaseDTO() {
    }

    public ModelBaseDTO(long id, int num) {
        this.id = id;
        this.num = num;
    }
}

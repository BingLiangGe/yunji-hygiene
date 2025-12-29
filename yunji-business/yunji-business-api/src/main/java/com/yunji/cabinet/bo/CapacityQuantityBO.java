package com.yunji.cabinet.bo;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class CapacityQuantityBO {

    private Long productId;
    private Integer distance;

}

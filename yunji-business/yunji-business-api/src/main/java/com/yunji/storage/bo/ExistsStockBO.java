package com.yunji.storage.bo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ExistsStockBO {

    private List<Long> productIds;
}

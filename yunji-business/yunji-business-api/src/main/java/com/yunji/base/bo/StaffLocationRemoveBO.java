package com.yunji.base.bo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class StaffLocationRemoveBO {

    private Long locationId;
    private List<Long> staffIds;

}

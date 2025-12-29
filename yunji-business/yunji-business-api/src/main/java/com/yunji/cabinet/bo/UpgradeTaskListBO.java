package com.yunji.cabinet.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpgradeTaskListBO {

    private Integer taskStatus;
    private List<String> codeList;
    private Integer infoStatus;
    private Integer whetherRetry;

}

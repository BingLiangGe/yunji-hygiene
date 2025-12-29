package com.yunji.cabinet.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpgradeInfoListBO {

    private String taskCode;
    private List<String> codeList;
    private Integer infoStatus;
    private Integer whetherRetry;
}

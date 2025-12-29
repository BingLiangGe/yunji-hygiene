package com.yunji.cabinet.bo;

import com.yunji.cabinet.domain.ContainerCell;
import com.yunji.cabinet.domain.ContainerDO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CabinetBO {
    private ContainerDO cabinet;
    private List<ContainerCell> cellList;
}

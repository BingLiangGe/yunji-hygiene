package com.yunji.cabinet.event;

import com.yunji.cabinet.domain.ContainerDO;
import lombok.Data;

import java.util.List;

@Data
public class ContainerCellCreateEvent {
    private List<Long> oldContainerIds;
    private List<ContainerDO> createList;
    private boolean empty;

    public ContainerCellCreateEvent(List<Long> oldContainerIds, List<ContainerDO> createList, boolean empty) {
        this.oldContainerIds = oldContainerIds;
        this.createList = createList;
        this.empty = empty;
    }
}

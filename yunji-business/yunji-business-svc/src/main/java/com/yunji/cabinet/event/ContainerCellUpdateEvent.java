package com.yunji.cabinet.event;

import com.yunji.cabinet.domain.ContainerDO;
import lombok.Data;

import java.util.List;

@Data
public class ContainerCellUpdateEvent {

    // 因为消息通知，所以原本好用的事件,现在需要多些冗余字段

    private List<ContainerDO> containers;

    private boolean sendMessage = true;

    public ContainerCellUpdateEvent(List<ContainerDO> containers) {
        this.containers = containers;
    }

    public ContainerCellUpdateEvent(List<ContainerDO> containers, boolean sendMessage) {
        this.containers = containers;
        this.sendMessage = sendMessage;
    }
}

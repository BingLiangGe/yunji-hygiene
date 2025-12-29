package com.yunji.storage.context;

import com.yunji.base.enums.SystemName;
import com.yunji.common.constant.LogicCode;
import com.yunji.common.enums.business.StorageStatus;
import com.yunji.common.enums.business.StorageType;
import com.yunji.common.utils.TimeUtils;
import com.yunji.common.utils.uuid.UUIDUtils;
import com.yunji.storage.domain.StorageTicketDO;
import com.yunji.storage.enums.DeletableStatus;
import com.yunji.storage.enums.StorageBusinessType;
import com.yunji.storage.event.StockCreateEvent;

public class StorageTicketBuilder {

    private final StorageTicketDO storageTicketDO;

    private StorageTicketBuilder() {
        this.storageTicketDO = new StorageTicketDO();
    }

    public static StorageTicketBuilder builder() {
        return new StorageTicketBuilder();
    }


    public StorageTicketBuilder buildEvent(StockCreateEvent event) {
        storageTicketDO.setBusinessId(event.getBusinessId());
        storageTicketDO.setBusinessCode(event.getBusinessCode());
        storageTicketDO.setBusinessType(StorageBusinessType.SALES_BUSINESS.getCode());
        storageTicketDO.setStorageType(StorageType.OUT_STORAGE.getCode());
        storageTicketDO.setDeletable(DeletableStatus.CAN_NOT.getCode());
        storageTicketDO.setTicketCode(UUIDUtils.outStorageCode());
        storageTicketDO.setOperateTime(TimeUtils.getNowDate());
        storageTicketDO.setOperateName(SystemName.ENABLED.getText());
        storageTicketDO.setStorageStatus(StorageStatus.WAIT_STORAGE.getCode());
        storageTicketDO.setUseStatus(LogicCode.YES);
        storageTicketDO.setBelongId(event.getBelongId());
        return this;
    }

    public StorageTicketDO build() {
        return this.storageTicketDO;
    }
}

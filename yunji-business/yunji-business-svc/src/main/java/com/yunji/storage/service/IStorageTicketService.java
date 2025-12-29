package com.yunji.storage.service;

import com.yunji.storage.bo.StorageTicketListQueryBO;
import com.yunji.storage.bo.StorageTicketSelectQueryBO;
import com.yunji.storage.domain.StorageTicketDO;

import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.service
 * @Title: IStorageTicketService
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-16 14:02:34      V1.0        HuaAo       新建类
 */

public interface IStorageTicketService {

    boolean create(StorageTicketDO storageTicket);

    StorageTicketDO select(Long ticketId);

    StorageTicketDO select(StorageTicketSelectQueryBO bo);

    boolean updateStorageTicket(StorageTicketDO storageTicket);

    boolean delete(Long... ticketIds);

    List<StorageTicketDO> search(StorageTicketListQueryBO build);

    void updateStatus(StorageTicketDO ticketDO);
}
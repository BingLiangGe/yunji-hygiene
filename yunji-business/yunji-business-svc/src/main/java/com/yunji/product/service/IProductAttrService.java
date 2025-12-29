package com.yunji.product.service;

import com.yunji.product.bo.AttrListQueryBO;
import com.yunji.product.domain.AttrDO;

import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.product.service
 * @Title: IProductAttrService
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-14 10:55:00      V1.0        HuaAo       新建类
 */

public interface IProductAttrService {

    boolean create(AttrDO attr);

    List<AttrDO> search(AttrListQueryBO param);

    boolean update(AttrDO update);

    boolean delete(Long... ids);
}
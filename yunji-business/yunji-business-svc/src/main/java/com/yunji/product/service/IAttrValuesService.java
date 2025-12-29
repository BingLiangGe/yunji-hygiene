package com.yunji.product.service;

import com.yunji.product.bo.AttrValuesListQueryBO;
import com.yunji.product.domain.AttrValuesDO;

import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.product.service
 * @Title: IAttrValuesService
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-14 11:26:52      V1.0        HuaAo       新建类
 */

public interface IAttrValuesService {

    boolean create(AttrValuesDO attrValues);

    List<AttrValuesDO> search(AttrValuesListQueryBO bo);

    boolean deleteByAttrIds(Long... attrId);

    boolean update(AttrValuesDO closeParam);
}
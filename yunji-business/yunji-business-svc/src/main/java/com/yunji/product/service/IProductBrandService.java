package com.yunji.product.service;

import com.yunji.product.domain.BrandDO;
import com.yunji.product.params.BrandParam;

import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.product.service
 * @Title: IProductBrandService
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-14 10:09:20      V1.0        HuaAo       新建类
 */

public interface IProductBrandService {

    boolean create(BrandDO brand);

    List<BrandDO> search(BrandParam param);

    boolean update(BrandDO brand);

    void delete(Long... ids);

    BrandDO select(Long id);

    BrandDO getCacheById(Long id);
}
package com.yunji.cabinet.business;

import com.yunji.cabinet.domain.FillCargoInfoDO;
import com.yunji.cabinet.dto.FillCargoDTO;
import com.yunji.cabinet.service.impl.FillCargoInfoService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.cabinet.business
 * @Title: FillCargoBusiness
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-11-02 10:20:14      V1.0        HuaAo       新建类
 */
@Component
public class FillCargoBusiness {

    @Resource
    FillCargoInfoService fillCargoInfoService;

    public List<FillCargoInfoDO> search(FillCargoDTO param) {
        return fillCargoInfoService.search(param);
    }
}
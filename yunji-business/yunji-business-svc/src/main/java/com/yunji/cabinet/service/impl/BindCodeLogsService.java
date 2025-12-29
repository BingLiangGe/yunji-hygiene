package com.yunji.cabinet.service.impl;

import com.yunji.cabinet.dao.IBindCodeLogsDao;
import com.yunji.cabinet.domain.BindCodeLogsDO;
import com.yunji.cabinet.dto.DeviceBindDTO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class BindCodeLogsService {

    @Resource
    private IBindCodeLogsDao bindCodeLogsDao;

    /**
     * @Title bindLog
     * @Desc 绑定日志信息
     * @Date 2024-06-07 15:33:05.387
     */
    public boolean bindLog(DeviceBindDTO dto) {
        BindCodeLogsDO log = new BindCodeLogsDO();
        log.setImei(dto.getImei());
        log.setQrCode(dto.getQrCode());
        log.setSn(dto.getSn());
        log.setOperateType(1);
        return bindCodeLogsDao.save(log);
    }

    /**
     * @Title unbindLog
     * @Desc 绑定日志信息
     * @Date 2024-06-07 15:33:05.387
     */
    public boolean unbindLog(DeviceBindDTO dto) {
        BindCodeLogsDO log = new BindCodeLogsDO();
        log.setImei(dto.getImei());
        log.setQrCode(dto.getQrCode());
        log.setSn(dto.getSn());
        log.setOperateType(2);
        return bindCodeLogsDao.save(log);
    }
}

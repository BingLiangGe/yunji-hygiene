package com.yunji.cabinet.context.engine;

import com.yunji.cabinet.cache.CabinetCache;
import com.yunji.cabinet.device.DeviceAssert;
import com.yunji.cabinet.device.DeviceCacheCode;
import com.yunji.cabinet.domain.ContainerDO;
import com.yunji.cabinet.dto.DeviceBindDTO;
import com.yunji.cabinet.enums.UseStatus;
import com.yunji.common.exception.device.DeviceErrorEnum;
import com.yunji.common.model.cache.ContainerTypeCacheDTO;
import com.yunji.common.utils.TimeUtils;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.system.context.SystemUtil;

import java.util.Date;

/**
 * @author : peter-zhu
 * @date : 2025/1/15 11:38
 * @description : TODO
 **/
public class CabinetInitData {

    public static final String CABINET_DEFAULT_PREFIX = "柜";

    /**
     * @author : peter-zhu
     * @date : 2025/1/15 11:39
     * @description : 工厂测试启用后初始化数据
     */
    public static ContainerDO initByDevice(DeviceBindDTO bind) {
        String typeCode = bind.getContainerType();
        ContainerDO cabinet = new ContainerDO();
        cabinet.setContainerName(CABINET_DEFAULT_PREFIX + TimeUtils.dateTimeNow());
        cabinet.setTypeCode(typeCode);
        ContainerTypeCacheDTO containerType = CabinetCache.getContainerType(typeCode);
        DeviceAssert.isTrue(BeanUtils.isNotNull(containerType), DeviceErrorEnum.CHECKED_212509, bind.getImei());
        cabinet.setNums(containerType.getNums());
        cabinet.setQrcode(bind.getQrCode());
        cabinet.setChipImei(bind.getImei());
        cabinet.setChipSn(bind.getSn());
        cabinet.setUseStatus(UseStatus.DISUSE.getCode());
        cabinet.setOnlineStatus(1);
        cabinet.setOnlineTime(new Date());
        cabinet.setVersion(SystemUtil.redisCache().get(DeviceCacheCode.DEVICE_VERSION + bind.getImei()));
        return cabinet;
    }

}

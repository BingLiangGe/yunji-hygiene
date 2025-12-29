package com.yunji.cabinet.dto.device;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @version 1.0
 * @Project yunji-hygiene
 * @Package com.yunji.netty.domain
 * @FileName CabinetUpgrade.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-08-08 17:58:35
 * @Description 货柜升级对象
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * HuaAo0803@163.com	2024-08-08 17:58:35		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UpgradeCommandDTO extends DeviceCommandDTO implements Serializable {
    private static final long serialVersionUID = 394765853316007694L;
    private Long fileId;
    private Long infoId;
    private byte[] pack;
    private String versionPrefix;
    private String version;

    public UpgradeCommandDTO() {
    }

    public UpgradeCommandDTO(String imei, Long fileId, Long infoId, byte[] pack, String versionPrefix, String version) {
        super(null, -1, null, imei);
        this.fileId = fileId;
        this.infoId = infoId;
        this.pack = pack;
        this.versionPrefix = versionPrefix;
        this.version = version;
    }
}
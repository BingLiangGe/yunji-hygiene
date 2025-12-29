package com.yunji.common.constant;

/**
 * @author : peter-zhu
 * @date : 2025/9/26 15:40
 * @description : TODO
 **/
public class MqConstant {
    private static final String DEVICE_PREFIX = "device.";
//    public static final String DEVICE_EXCHANGE_NAME = DEVICE_PREFIX + "topic";

//    public static final String DEVICE_ROUTING = DEVICE_PREFIX + "*";
//    public static final String DEVICE_UPGRADE_ROUTING = DEVICE_PREFIX + "upgrade.*";
//    public static final String DEVICE_HYGIENE_ROUTING = DEVICE_PREFIX + "report.status.hygiene";
//    public static final String DEVICE_TISSUE_ROUTING = DEVICE_PREFIX + "report.status.tissue";
//    public static final String DEVICE_VERSION_ROUTING = DEVICE_PREFIX + "report.version";

    public static final String DEVICE_QUEUE = DEVICE_PREFIX + "queue";
    public static final String DEVICE_UPGRADE_QUEUE = DEVICE_PREFIX + "upgrade.queue";
    public static final String DEVICE_HYGIENE_QUEUE = DEVICE_PREFIX + "hygiene.queue";
    public static final String DEVICE_TISSUE_QUEUE = DEVICE_PREFIX + "tissue.queue";
    public static final String DEVICE_VERSION_QUEUE = DEVICE_PREFIX + "version.queue";
}
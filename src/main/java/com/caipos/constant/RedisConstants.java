package com.caipos.constant;

/**
 * Redis常量
 */
public class RedisConstants {
    // 设备状态缓存前缀
    public static final String DEVICE_STATUS_PREFIX = "device:status:";
    
    // 传感器数据缓存前缀
    public static final String SENSOR_DATA_PREFIX = "sensor:data:";
    
    // 设备控制指令缓存前缀
    public static final String DEVICE_CONTROL_PREFIX = "device:control:";
    
    // 预警信息缓存前缀
    public static final String WARNING_PREFIX = "warning:";
    
    // 设备在线状态集合
    public static final String DEVICE_ONLINE_SET = "device:online:set";
    
    // 设备心跳缓存时间(秒)
    public static final int DEVICE_HEARTBEAT_EXPIRE = 3600;
    
    // 传感器数据缓存时间(秒)
    public static final int SENSOR_DATA_EXPIRE = 300;
}

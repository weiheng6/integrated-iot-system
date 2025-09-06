package com.caipos.constant;

/**
 * 通用常量
 */
public class CommonConstants {
    // 成功状态码
    public static final int SUCCESS = 200;
    
    // 失败状态码
    public static final int FAIL = 500;
    
    // 设备状态 - 离线
    public static final int DEVICE_STATUS_OFFLINE = 0;
    
    // 设备状态 - 在线
    public static final int DEVICE_STATUS_ONLINE = 1;
    
    // 设备状态 - 故障
    public static final int DEVICE_STATUS_ERROR = 2;
    
    // 预警类型 - 传感器阈值
    public static final int WARNING_TYPE_THRESHOLD = 1;
    
    // 预警类型 - 设备离线
    public static final int WARNING_TYPE_OFFLINE = 2;
    
    // 预警级别 - 一般
    public static final int WARNING_LEVEL_NORMAL = 1;
    
    // 预警级别 - 严重
    public static final int WARNING_LEVEL_SERIOUS = 2;
    
    // 预警级别 - 紧急
    public static final int WARNING_LEVEL_EMERGENCY = 3;
    
    // 预警状态 - 未处理
    public static final int WARNING_STATUS_UNHANDLED = 0;
    
    // 预警状态 - 已处理
    public static final int WARNING_STATUS_HANDLED = 1;
}

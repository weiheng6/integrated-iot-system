package com.caipos.entity.tdengine;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DeviceStatus {
    private LocalDateTime ts;
    private Integer status;
    private Integer signalStrength;
    private Integer batteryLevel;
    private String firmwareVersion;
    
    // 标签字段
    private String deviceId;
    private String deviceType;
}

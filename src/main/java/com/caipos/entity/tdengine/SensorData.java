package com.caipos.entity.tdengine;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SensorData {
    private LocalDateTime ts;
    private Double value;
    private Integer status;
    private Integer quality;
    
    // 标签字段
    private String deviceId;
    private String sensorId;
    private String sensorType;
    private String unit;
}

package com.caipos.entity.tdengine;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class WarningRecord {
    private LocalDateTime ts;
    private Integer warningType;
    private String content;
    private Integer level;
    private Integer status;
    
    // 标签字段
    private String deviceId;
    private String sensorId;
}

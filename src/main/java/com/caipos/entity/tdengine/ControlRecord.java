package com.caipos.entity.tdengine;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ControlRecord {
    private LocalDateTime ts;
    private String command;
    private String param;
    private Integer status;
    private String result;
    
    // 标签字段
    private String deviceId;
    private String operator;
    private String commandId;
}

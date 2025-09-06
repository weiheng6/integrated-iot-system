package com.caipos.entity.mysql;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sensor")
public class Sensor {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String sensorId;
    private String deviceId;
    private String sensorName;
    private String sensorType;
    private String unit;
    private Double minValue;
    private Double maxValue;
    private Double warningMin;
    private Double warningMax;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

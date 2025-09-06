package com.caipos.entity.mysql;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("device")
public class Device {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String deviceId;
    private String deviceName;
    private String deviceType;
    private String ipAddress;
    private Integer port;
    private String location;
    private Integer status;
    private LocalDateTime lastOnlineTime;
    private String firmwareVersion;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

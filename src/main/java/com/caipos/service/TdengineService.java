package com.caipos.service;

import com.caipos.entity.tdengine.ControlRecord;
import com.caipos.entity.tdengine.DeviceStatus;
import com.caipos.entity.tdengine.SensorData;
import com.caipos.entity.tdengine.WarningRecord;

import java.time.LocalDateTime;
import java.util.List;

public interface TdengineService {

    /**
     * 插入传感器数据
     */
    void insertSensorData(SensorData data);

    /**
     * 插入控制记录
     */
    void insertControlRecord(ControlRecord record);

    /**
     * 更新控制记录
     */
    void updateControlRecord(ControlRecord record);

    /**
     * 插入预警记录
     */
    void insertWarningRecord(WarningRecord record);

    /**
     * 更新预警状态
     */
    void updateWarningStatus(String deviceId, String ts, int status);

    /**
     * 插入设备状态
     */
    void insertDeviceStatus(DeviceStatus status);

    /**
     * 获取传感器历史数据
     */
    List<SensorData> getSensorHistoryData(String deviceId, String sensorId,
                                         LocalDateTime startTime, LocalDateTime endTime, int limit);

    /**
     * 获取设备最后状态
     */
    DeviceStatus getDeviceLastStatus(String deviceId);
}

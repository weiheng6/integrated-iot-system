package com.caipos.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.caipos.entity.mysql.Sensor;
import com.caipos.entity.tdengine.SensorData;

import java.time.LocalDateTime;
import java.util.List;

public interface SensorService extends IService<Sensor> {

    /**
     * 根据设备ID获取传感器列表
     */
    List<Sensor> getSensorsByDeviceId(String deviceId);

    /**
     * 检查传感器数据是否超出阈值
     */
    boolean checkThreshold(String sensorId, double value);

    /**
     * 获取传感器阈值信息
     */
    Sensor getSensorThreshold(String sensorId);

    /**
     * 获取传感器历史数据
     */
    List<SensorData> getSensorHistoryData(String deviceId, String sensorId, 
                                         LocalDateTime startTime, LocalDateTime endTime, int limit);
}

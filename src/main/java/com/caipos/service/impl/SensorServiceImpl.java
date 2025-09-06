package com.caipos.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.caipos.entity.mysql.Sensor;
import com.caipos.entity.tdengine.SensorData;
import com.caipos.mapper.mysql.SensorMapper;
import com.caipos.service.SensorService;
import com.caipos.service.TdengineService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SensorServiceImpl extends ServiceImpl<SensorMapper, Sensor> implements SensorService {

    private final TdengineService tdengineService;

    public SensorServiceImpl(TdengineService tdengineService) {
        this.tdengineService = tdengineService;
    }

    @Override
    public List<Sensor> getSensorsByDeviceId(String deviceId) {
        return baseMapper.selectList(new QueryWrapper<Sensor>()
                .eq("device_id", deviceId)
                .eq("status", 1)); // 只查询启用的传感器
    }

    @Override
    public boolean checkThreshold(String sensorId, double value) {
        Sensor sensor = getById(sensorId);
        if (sensor == null) {
            return false;
        }
        
        // 检查是否超出阈值范围
        if (sensor.getWarningMin() != null && value < sensor.getWarningMin()) {
            return true;
        }
        
        if (sensor.getWarningMax() != null && value > sensor.getWarningMax()) {
            return true;
        }
        
        return false;
    }

    @Override
    public Sensor getSensorThreshold(String sensorId) {
        return baseMapper.selectOne(new QueryWrapper<Sensor>()
                .eq("sensor_id", sensorId)
                .select("sensor_id", "device_id", "warning_min", "warning_max"));
    }

    @Override
    public List<SensorData> getSensorHistoryData(String deviceId, String sensorId,
                                                LocalDateTime startTime, LocalDateTime endTime, int limit) {
        return tdengineService.getSensorHistoryData(deviceId, sensorId, startTime, endTime, limit);
    }
}

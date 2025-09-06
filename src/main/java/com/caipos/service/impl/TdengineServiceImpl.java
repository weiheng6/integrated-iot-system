package com.caipos.service.impl;

import com.caipos.entity.tdengine.ControlRecord;
import com.caipos.entity.tdengine.DeviceStatus;
import com.caipos.entity.tdengine.SensorData;
import com.caipos.entity.tdengine.WarningRecord;
import com.caipos.mapper.tdengine.ControlRecordMapper;
import com.caipos.mapper.tdengine.DeviceStatusMapper;
import com.caipos.mapper.tdengine.SensorDataMapper;
import com.caipos.mapper.tdengine.WarningRecordMapper;
import com.caipos.service.TdengineService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TdengineServiceImpl implements TdengineService {

    private final SensorDataMapper sensorDataMapper;
    private final ControlRecordMapper controlRecordMapper;
    private final WarningRecordMapper warningRecordMapper;
    private final DeviceStatusMapper deviceStatusMapper;

    public TdengineServiceImpl(SensorDataMapper sensorDataMapper,
                              ControlRecordMapper controlRecordMapper,
                              WarningRecordMapper warningRecordMapper,
                              DeviceStatusMapper deviceStatusMapper) {
        this.sensorDataMapper = sensorDataMapper;
        this.controlRecordMapper = controlRecordMapper;
        this.warningRecordMapper = warningRecordMapper;
        this.deviceStatusMapper = deviceStatusMapper;
    }

    @Override
    @Transactional
    public void insertSensorData(SensorData data) {
        // TDengine通常按设备或时间分表，这里简单使用设备ID作为表名
        String tableName = "sensor_data_" + data.getDeviceId().replaceAll("[^a-zA-Z0-9_]", "_");
        sensorDataMapper.insert(tableName, data);
    }

    @Override
    @Transactional
    public void insertControlRecord(ControlRecord record) {
        String tableName = "control_record_" + record.getDeviceId().replaceAll("[^a-zA-Z0-9_]", "_");
        controlRecordMapper.insert(tableName, record);
    }

    @Override
    @Transactional
    public void updateControlRecord(ControlRecord record) {
        String tableName = "control_record_" + record.getDeviceId().replaceAll("[^a-zA-Z0-9_]", "_");
        controlRecordMapper.updateStatusAndResult(tableName, record.getDeviceId(), 
                record.getCommandId(), record.getStatus(), record.getResult());
    }

    @Override
    @Transactional
    public void insertWarningRecord(WarningRecord record) {
        String tableName = "warning_record_" + record.getDeviceId().replaceAll("[^a-zA-Z0-9_]", "_");
        warningRecordMapper.insert(tableName, record);
    }

    @Override
    @Transactional
    public void updateWarningStatus(String deviceId, String ts, int status) {
        String tableName = "warning_record_" + deviceId.replaceAll("[^a-zA-Z0-9_]", "_");
        warningRecordMapper.updateStatus(tableName, deviceId, ts, status);
    }

    @Override
    @Transactional
    public void insertDeviceStatus(DeviceStatus status) {
        String tableName = "device_status_" + status.getDeviceId().replaceAll("[^a-zA-Z0-9_]", "_");
        deviceStatusMapper.insert(tableName, status);
    }

    @Override
    public List<SensorData> getSensorHistoryData(String deviceId, String sensorId,
                                                LocalDateTime startTime, LocalDateTime endTime, int limit) {
        String tableName = "sensor_data_" + deviceId.replaceAll("[^a-zA-Z0-9_]", "_");
        return sensorDataMapper.queryByTimeRange(tableName, deviceId, sensorId, 
                startTime, endTime, limit);
    }

    @Override
    public DeviceStatus getDeviceLastStatus(String deviceId) {
        String tableName = "device_status_" + deviceId.replaceAll("[^a-zA-Z0-9_]", "_");
        return deviceStatusMapper.getLastStatus(tableName, deviceId);
    }
}

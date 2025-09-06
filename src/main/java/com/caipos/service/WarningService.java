package com.caipos.service;

import com.caipos.entity.tdengine.WarningRecord;

import java.util.List;

public interface WarningService {

    /**
     * 创建传感器阈值预警
     */
    void createThresholdWarning(String deviceId, String sensorId, double value, 
                               double min, double max, String content);

    /**
     * 创建设备离线预警
     */
    void createOfflineWarning(String deviceId, String content);

    /**
     * 处理预警
     */
    void handleWarning(String deviceId, String ts);

    /**
     * 获取设备的预警记录
     */
    List<WarningRecord> getWarningsByDeviceId(String deviceId, int limit);

    /**
     * 获取未处理的预警
     */
    List<WarningRecord> getUnhandledWarnings(int limit);
}

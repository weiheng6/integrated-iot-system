package com.caipos.service;

import com.caipos.entity.tdengine.DeviceStatus;
import com.caipos.entity.tdengine.SensorData;
import com.caipos.entity.tdengine.WarningRecord;

public interface WebSocketService {

    /**
     * 广播消息给所有客户端
     */
    void broadcastMessage(Object message);

    /**
     * 向特定设备的客户端发送消息
     */
    void sendMessageToDevice(String deviceId, Object message);

    /**
     * 发送传感器数据消息
     */
    void sendSensorDataMessage(SensorData data);

    /**
     * 发送设备状态消息
     */
    void sendDeviceStatusMessage(DeviceStatus status);

    /**
     * 发送预警消息
     */
    void sendWarningMessage(WarningRecord warning);
}

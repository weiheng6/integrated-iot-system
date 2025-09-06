package com.caipos.service.impl;

import com.caipos.entity.tdengine.DeviceStatus;
import com.caipos.entity.tdengine.SensorData;
import com.caipos.entity.tdengine.WarningRecord;
import com.caipos.service.WebSocketService;
import com.caipos.websocket.IoTWebSocketHandler;
import org.springframework.stereotype.Service;

@Service
public class WebSocketServiceImpl implements WebSocketService {

    private final IoTWebSocketHandler webSocketHandler;

    public WebSocketServiceImpl(IoTWebSocketHandler webSocketHandler) {
        this.webSocketHandler = webSocketHandler;
    }

    @Override
    public void broadcastMessage(Object message) {
        webSocketHandler.broadcastMessage(message);
    }

    @Override
    public void sendMessageToDevice(String deviceId, Object message) {
        webSocketHandler.sendMessageToDevice(deviceId, message);
    }

    @Override
    public void sendSensorDataMessage(SensorData data) {
        webSocketHandler.sendSensorDataMessage(data);
    }

    @Override
    public void sendDeviceStatusMessage(DeviceStatus status) {
        webSocketHandler.sendDeviceStatusMessage(status);
    }

    @Override
    public void sendWarningMessage(WarningRecord warning) {
        webSocketHandler.sendWarningMessage(warning);
    }
}

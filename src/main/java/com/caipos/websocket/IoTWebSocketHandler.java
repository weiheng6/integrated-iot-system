package com.caipos.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class IoTWebSocketHandler extends TextWebSocketHandler {

    // 存储会话，按设备ID分组
    private final Map<String, Set<WebSocketSession>> deviceSessions = new ConcurrentHashMap<>();
    // 存储所有会话
    private final Set<WebSocketSession> allSessions = ConcurrentHashMap.newKeySet();
    private final ObjectMapper objectMapper;

    public IoTWebSocketHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        log.info("WebSocket连接建立: {}", session.getId());
        allSessions.add(session);
        
        // 获取设备ID
        String deviceId = (String) session.getAttributes().get("deviceId");
        if (deviceId != null) {
            deviceSessions.computeIfAbsent(deviceId, k -> ConcurrentHashMap.newKeySet()).add(session);
            log.info("设备 {} 建立WebSocket连接", deviceId);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        log.info("WebSocket连接关闭: {}", session.getId());
        allSessions.remove(session);
        
        // 从设备会话中移除
        String deviceId = (String) session.getAttributes().get("deviceId");
        if (deviceId != null && deviceSessions.containsKey(deviceId)) {
            deviceSessions.get(deviceId).remove(session);
            if (deviceSessions.get(deviceId).isEmpty()) {
                deviceSessions.remove(deviceId);
            }
            log.info("设备 {} 关闭WebSocket连接", deviceId);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        log.info("收到WebSocket消息: {}", message.getPayload());
        // 可以处理来自前端的消息
    }

    /**
     * 向所有客户端发送消息
     */
    public void broadcastMessage(Object message) {
        try {
            String jsonMessage = objectMapper.writeValueAsString(message);
            TextMessage textMessage = new TextMessage(jsonMessage);
            
            for (WebSocketSession session : allSessions) {
                if (session.isOpen()) {
                    session.sendMessage(textMessage);
                }
            }
        } catch (Exception e) {
            log.error("广播WebSocket消息失败", e);
        }
    }

    /**
     * 向特定设备的客户端发送消息
     */
    public void sendMessageToDevice(String deviceId, Object message) {
        if (!deviceSessions.containsKey(deviceId)) {
            return;
        }
        
        try {
            String jsonMessage = objectMapper.writeValueAsString(message);
            TextMessage textMessage = new TextMessage(jsonMessage);
            
            for (WebSocketSession session : deviceSessions.get(deviceId)) {
                if (session.isOpen()) {
                    session.sendMessage(textMessage);
                }
            }
        } catch (Exception e) {
            log.error("向设备 {} 发送WebSocket消息失败", deviceId, e);
        }
    }

    /**
     * 发送传感器数据消息
     */
    public void sendSensorDataMessage(Object data) {
        try {
            // 如果是传感器数据，获取设备ID并只发送给关注该设备的客户端
            if (data instanceof com.caipos.entity.tdengine.SensorData sensorData) {
                sendMessageToDevice(sensorData.getDeviceId(), wrapMessage("sensor_data", sensorData));
            } else {
                broadcastMessage(wrapMessage("sensor_data", data));
            }
        } catch (Exception e) {
            log.error("发送传感器数据WebSocket消息失败", e);
        }
    }

    /**
     * 发送设备状态消息
     */
    public void sendDeviceStatusMessage(Object status) {
        try {
            // 如果是设备状态，获取设备ID并只发送给关注该设备的客户端
            if (status instanceof com.caipos.entity.tdengine.DeviceStatus deviceStatus) {
                sendMessageToDevice(deviceStatus.getDeviceId(), wrapMessage("device_status", deviceStatus));
            } else {
                broadcastMessage(wrapMessage("device_status", status));
            }
        } catch (Exception e) {
            log.error("发送设备状态WebSocket消息失败", e);
        }
    }

    /**
     * 发送预警消息
     */
    public void sendWarningMessage(Object warning) {
        try {
            // 如果是预警消息，获取设备ID并只发送给关注该设备的客户端
            if (warning instanceof com.caipos.entity.tdengine.WarningRecord warningRecord) {
                sendMessageToDevice(warningRecord.getDeviceId(), wrapMessage("warning", warningRecord));
                // 同时广播给管理员
                broadcastMessage(wrapMessage("warning", warningRecord));
            } else {
                broadcastMessage(wrapMessage("warning", warning));
            }
        } catch (Exception e) {
            log.error("发送预警WebSocket消息失败", e);
        }
    }

    /**
     * 包装消息格式
     */
    private Map<String, Object> wrapMessage(String type, Object data) {
        Map<String, Object> message = new ConcurrentHashMap<>();
        message.put("type", type);
        message.put("timestamp", System.currentTimeMillis());
        message.put("data", data);
        return message;
    }
}

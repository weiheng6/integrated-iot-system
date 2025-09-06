package com.caipos.service.actor;

import akka.actor.AbstractActor;
import akka.actor.Props;
import com.caipos.constant.CommonConstants;
import com.caipos.entity.tdengine.SensorData;
import com.caipos.entity.tdengine.DeviceStatus;
import com.caipos.service.DeviceService;
import com.caipos.service.SensorService;
import com.caipos.service.TdengineService;
import com.caipos.service.WarningService;
import com.caipos.service.WebSocketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;

@Slf4j
public class DeviceActor extends AbstractActor {

    private final String deviceId;
    private final DeviceService deviceService;
    private final SensorService sensorService;
    private final TdengineService tdengineService;
    private final WarningService warningService;
    private final WebSocketService webSocketService;

    public DeviceActor(String deviceId, ApplicationContext context) {
        this.deviceId = deviceId;
        this.deviceService = context.getBean(DeviceService.class);
        this.sensorService = context.getBean(SensorService.class);
        this.tdengineService = context.getBean(TdengineService.class);
        this.warningService = context.getBean(WarningService.class);
        this.webSocketService = context.getBean(WebSocketService.class);
    }

    public static Props props(String deviceId, ApplicationContext context) {
        return Props.create(DeviceActor.class, () -> new DeviceActor(deviceId, context));
    }

    @Override
    public Receive createReceive() {
        return receiveBuilder()
                .match(SensorData.class, this::handleSensorData)
                .match(DeviceStatus.class, this::handleDeviceStatus)
                .match(DeviceManagerActor.ControlCommand.class, this::handleControlCommand)
                .matchAny(this::handleUnknown)
                .build();
    }

    /**
     * 处理传感器数据
     */
    private void handleSensorData(SensorData data) {
        log.debug("处理传感器数据: deviceId={}, sensorId={}, value={}",
                data.getDeviceId(), data.getSensorId(), data.getValue());

        try {
            // 保存传感器数据到TDengine
            tdengineService.insertSensorData(data);
            
            // 检查是否超出阈值
            boolean isOverThreshold = sensorService.checkThreshold(data.getSensorId(), data.getValue());
            if (isOverThreshold) {
                // 获取传感器阈值信息
                var sensor = sensorService.getSensorThreshold(data.getSensorId());
                if (sensor != null) {
                    String content = String.format("传感器[%s]数值超出阈值范围，当前值: %s, 阈值范围: [%s, %s]",
                            data.getSensorId(), data.getValue(), sensor.getWarningMin(), sensor.getWarningMax());
                    
                    // 创建阈值预警
                    warningService.createThresholdWarning(
                            data.getDeviceId(), 
                            data.getSensorId(), 
                            data.getValue(),
                            sensor.getWarningMin() != null ? sensor.getWarningMin() : 0,
                            sensor.getWarningMax() != null ? sensor.getWarningMax() : 0,
                            content);
                }
            }
            
            // 通过WebSocket推送实时数据
            webSocketService.sendSensorDataMessage(data);
            
        } catch (Exception e) {
            log.error("处理传感器数据失败", e);
        }
    }

    /**
     * 处理设备状态
     */
    private void handleDeviceStatus(DeviceStatus status) {
        log.debug("处理设备状态: deviceId={}, status={}", status.getDeviceId(), status.getStatus());

        try {
            // 保存设备状态到TDengine
            tdengineService.insertDeviceStatus(status);
            
            // 更新设备在线状态
            deviceService.updateDeviceStatus(status.getDeviceId(), status.getStatus());
            
            // 如果设备离线，创建离线预警
            if (status.getStatus() == CommonConstants.DEVICE_STATUS_OFFLINE) {
                warningService.createOfflineWarning(status.getDeviceId(), 
                        "设备离线: " + status.getDeviceId());
            }
            
            // 通过WebSocket推送设备状态
            webSocketService.sendDeviceStatusMessage(status);
            
        } catch (Exception e) {
            log.error("处理设备状态失败", e);
        }
    }

    /**
     * 处理控制指令
     */
    private void handleControlCommand(DeviceManagerActor.ControlCommand command) {
        log.debug("处理控制指令: deviceId={}, command={}", command.getDeviceId(), command.getCommand());
        
        // 这里可以添加控制指令的处理逻辑
        // 例如：通过MQTT发送控制指令到设备
    }

    /**
     * 处理未知消息
     */
    private void handleUnknown(Object message) {
        log.warn("收到未知消息: {}", message);
    }
}

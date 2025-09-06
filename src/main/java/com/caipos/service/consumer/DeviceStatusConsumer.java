package com.caipos.service.consumer;

import akka.actor.ActorRef;
import com.caipos.constant.RabbitMqConstants;
import com.caipos.entity.tdengine.DeviceStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class DeviceStatusConsumer {
    
    private final ActorRef deviceManagerActor;
    private final ObjectMapper objectMapper;
    
    public DeviceStatusConsumer(ActorRef deviceManagerActor, ObjectMapper objectMapper) {
        this.deviceManagerActor = deviceManagerActor;
        this.objectMapper = objectMapper;
    }
    
    @RabbitListener(queues = RabbitMqConstants.DEVICE_STATUS_QUEUE)
    public void handleDeviceStatus(String message) {
        try {
            log.info("收到设备状态消息: {}", message);
            
            // 解析消息
            DeviceStatus deviceStatus = objectMapper.readValue(message, DeviceStatus.class);
            
            // 发送到Akka Actor处理
            deviceManagerActor.tell(deviceStatus, ActorRef.noSender());
            
        } catch (Exception e) {
            log.error("处理设备状态消息失败", e);
        }
    }
}

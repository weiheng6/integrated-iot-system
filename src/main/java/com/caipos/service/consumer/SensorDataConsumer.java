package com.caipos.service.consumer;

import akka.actor.ActorRef;
import com.caipos.constant.RabbitMqConstants;
import com.caipos.entity.tdengine.SensorData;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class SensorDataConsumer {
    
    private final ActorRef deviceManagerActor;
    private final ObjectMapper objectMapper;
    
    public SensorDataConsumer(ActorRef deviceManagerActor, ObjectMapper objectMapper) {
        this.deviceManagerActor = deviceManagerActor;
        this.objectMapper = objectMapper;
    }
    
    @RabbitListener(queues = RabbitMqConstants.SENSOR_DATA_QUEUE)
    public void handleSensorData(String message) {
        try {
            log.info("收到传感器数据消息: {}", message);
            
            // 解析消息
            SensorData sensorData = objectMapper.readValue(message, SensorData.class);
            
            // 发送到Akka Actor处理
            deviceManagerActor.tell(sensorData, ActorRef.noSender());
            
        } catch (Exception e) {
            log.error("处理传感器数据消息失败", e);
        }
    }
}

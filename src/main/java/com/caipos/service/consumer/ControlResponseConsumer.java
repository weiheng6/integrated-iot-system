package com.caipos.service.consumer;

import com.caipos.constant.RabbitMqConstants;
import com.caipos.service.ControlService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ControlResponseConsumer {
    
    private final ControlService controlService;
    private final ObjectMapper objectMapper;
    
    public ControlResponseConsumer(ControlService controlService, ObjectMapper objectMapper) {
        this.controlService = controlService;
        this.objectMapper = objectMapper;
    }
    
    @RabbitListener(queues = RabbitMqConstants.DEVICE_CONTROL_QUEUE)
    public void handleControlResponse(String message) {
        try {
            log.info("收到控制响应消息: {}", message);
            
            // 解析消息
            JsonNode jsonNode = objectMapper.readTree(message);
            String commandId = jsonNode.get("commandId").asText();
            int status = jsonNode.get("status").asInt();
            String result = jsonNode.get("result").asText();
            
            // 处理控制响应
            controlService.handleControlResponse(commandId, status, result);
            
        } catch (Exception e) {
            log.error("处理控制响应消息失败", e);
        }
    }
}

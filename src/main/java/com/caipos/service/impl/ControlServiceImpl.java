package com.caipos.service.impl;

import com.caipos.constant.CommonConstants;
import com.caipos.constant.RedisConstants;
import com.caipos.constant.RabbitMqConstants;
import com.caipos.entity.tdengine.ControlRecord;
import com.caipos.exception.BusinessException;
import com.caipos.service.ControlService;
import com.caipos.service.DeviceService;
import com.caipos.service.TdengineService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class ControlServiceImpl implements ControlService {
    
    private final RabbitTemplate rabbitTemplate;
    private final TdengineService tdengineService;
    private final DeviceService deviceService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    
    public ControlServiceImpl(RabbitTemplate rabbitTemplate,
                            TdengineService tdengineService,
                            DeviceService deviceService,
                            RedisTemplate<String, Object> redisTemplate,
                            ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.tdengineService = tdengineService;
        this.deviceService = deviceService;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }
    
    @Override
    @Transactional
    public String sendControlCommand(String deviceId, String command, String param, String operator) {
        // 检查设备是否在线
        if (!deviceService.isDeviceOnline(deviceId)) {
            log.warn("设备不在线，无法发送控制指令: {}", deviceId);
            throw new BusinessException("设备不在线，无法发送控制指令");
        }
        
        // 生成指令ID
        String commandId = UUID.randomUUID().toString();
        
        // 创建控制记录
        ControlRecord controlRecord = new ControlRecord();
        controlRecord.setTs(LocalDateTime.now());
        controlRecord.setCommand(command);
        controlRecord.setParam(param);
        controlRecord.setStatus(0); // 0-未执行
        controlRecord.setDeviceId(deviceId);
        controlRecord.setOperator(operator);
        controlRecord.setCommandId(commandId);
        
        // 保存控制记录到TDengine
        tdengineService.insertControlRecord(controlRecord);
        
        // 存储到Redis，等待设备响应
        String redisKey = RedisConstants.DEVICE_CONTROL_PREFIX + commandId;
        try {
            redisTemplate.opsForValue().set(redisKey, objectMapper.writeValueAsString(controlRecord), 
                    5, TimeUnit.MINUTES);
        } catch (JsonProcessingException e) {
            log.error("序列化控制记录失败", e);
            throw new BusinessException("发送控制指令失败");
        }
        
        // 发送控制指令到RabbitMQ
        try {
            ControlMessage message = new ControlMessage(commandId, deviceId, command, param);
            rabbitTemplate.convertAndSend(RabbitMqConstants.IOT_EXCHANGE,
                    RabbitMqConstants.DEVICE_CONTROL_ROUTING_KEY, 
                    objectMapper.writeValueAsString(message));
        } catch (JsonProcessingException e) {
            log.error("序列化控制消息失败", e);
            throw new BusinessException("发送控制指令失败");
        }
        
        log.info("发送控制指令成功: commandId={}, deviceId={}, command={}", 
                commandId, deviceId, command);
        
        return commandId;
    }
    
    @Override
    public void handleControlResponse(String commandId, int status, String result) {
        String redisKey = RedisConstants.DEVICE_CONTROL_PREFIX + commandId;
        
        // 从Redis获取控制记录
        String recordJson = (String) redisTemplate.opsForValue().get(redisKey);
        if (recordJson == null) {
            log.warn("未找到对应的控制指令记录: {}", commandId);
            return;
        }
        
        try {
            ControlRecord controlRecord = objectMapper.readValue(recordJson, ControlRecord.class);
            
            // 更新控制记录状态和结果
            controlRecord.setStatus(status);
            controlRecord.setResult(result);
            
            // 更新TDengine中的记录
            tdengineService.updateControlRecord(controlRecord);
            
            // 从Redis移除
            redisTemplate.delete(redisKey);
            
            log.info("处理控制指令响应成功: commandId={}, status={}", commandId, status);
        } catch (JsonProcessingException e) {
            log.error("处理控制指令响应失败", e);
        }
    }
    
    @Override
    public ControlRecord getControlResult(String commandId) {
        String redisKey = RedisConstants.DEVICE_CONTROL_PREFIX + commandId;
        String recordJson = (String) redisTemplate.opsForValue().get(redisKey);
        
        if (recordJson == null) {
            return null;
        }
        
        try {
            return objectMapper.readValue(recordJson, ControlRecord.class);
        } catch (JsonProcessingException e) {
            log.error("解析控制结果失败", e);
            return null;
        }
    }
    
    // 内部类：控制消息
    public static class ControlMessage {
        private String commandId;
        private String deviceId;
        private String command;
        private String param;
        
        public ControlMessage(String commandId, String deviceId, String command, String param) {
            this.commandId = commandId;
            this.deviceId = deviceId;
            this.command = command;
            this.param = param;
        }
        
        // getter and setter
        public String getCommandId() { return commandId; }
        public void setCommandId(String commandId) { this.commandId = commandId; }
        public String getDeviceId() { return deviceId; }
        public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
        public String getCommand() { return command; }
        public void setCommand(String command) { this.command = command; }
        public String getParam() { return param; }
        public void setParam(String param) { this.param = param; }
    }
}

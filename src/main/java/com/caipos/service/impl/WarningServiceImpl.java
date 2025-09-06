package com.caipos.service.impl;

import com.caipos.constant.CommonConstants;
import com.caipos.entity.tdengine.WarningRecord;
import com.caipos.service.TdengineService;
import com.caipos.service.WarningService;
import com.caipos.service.WebSocketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class WarningServiceImpl implements WarningService {

    private final TdengineService tdengineService;
    private final WebSocketService webSocketService;

    public WarningServiceImpl(TdengineService tdengineService, WebSocketService webSocketService) {
        this.tdengineService = tdengineService;
        this.webSocketService = webSocketService;
    }

    @Override
    @Transactional
    public void createThresholdWarning(String deviceId, String sensorId, double value,
                                      double min, double max, String content) {
        WarningRecord warning = new WarningRecord();
        warning.setTs(LocalDateTime.now());
        warning.setWarningType(CommonConstants.WARNING_TYPE_THRESHOLD);
        warning.setContent(content);
        
        // 根据超出范围的程度设置预警级别
        double range = max - min;
        double overValue;
        
        if (value < min) {
            overValue = min - value;
        } else {
            overValue = value - max;
        }
        
        // 设置预警级别
        if (overValue > range * 0.5) {
            warning.setLevel(CommonConstants.WARNING_LEVEL_EMERGENCY);
        } else if (overValue > range * 0.2) {
            warning.setLevel(CommonConstants.WARNING_LEVEL_SERIOUS);
        } else {
            warning.setLevel(CommonConstants.WARNING_LEVEL_NORMAL);
        }
        
        warning.setStatus(CommonConstants.WARNING_STATUS_UNHANDLED);
        warning.setDeviceId(deviceId);
        warning.setSensorId(sensorId);
        
        // 保存预警记录
        tdengineService.insertWarningRecord(warning);
        
        // 通过WebSocket推送预警信息给前端
        webSocketService.sendWarningMessage(warning);
        
        log.warn("传感器阈值预警: deviceId={}, sensorId={}, value={}, content={}",
                deviceId, sensorId, value, content);
    }

    @Override
    @Transactional
    public void createOfflineWarning(String deviceId, String content) {
        WarningRecord warning = new WarningRecord();
        warning.setTs(LocalDateTime.now());
        warning.setWarningType(CommonConstants.WARNING_TYPE_OFFLINE);
        warning.setContent(content);
        warning.setLevel(CommonConstants.WARNING_LEVEL_SERIOUS);
        warning.setStatus(CommonConstants.WARNING_STATUS_UNHANDLED);
        warning.setDeviceId(deviceId);
        warning.setSensorId("");
        
        // 保存预警记录
        tdengineService.insertWarningRecord(warning);
        
        // 通过WebSocket推送预警信息给前端
        webSocketService.sendWarningMessage(warning);
        
        log.warn("设备离线预警: deviceId={}, content={}", deviceId, content);
    }

    @Override
    @Transactional
    public void handleWarning(String deviceId, String ts) {
        tdengineService.updateWarningStatus(deviceId, ts, CommonConstants.WARNING_STATUS_HANDLED);
        log.info("处理预警: deviceId={}, ts={}", deviceId, ts);
    }

    @Override
    public List<WarningRecord> getWarningsByDeviceId(String deviceId, int limit) {
        // 实际实现需要调用TDengineService获取数据
        return List.of();
    }

    @Override
    public List<WarningRecord> getUnhandledWarnings(int limit) {
        // 实际实现需要调用TDengineService获取数据
        return List.of();
    }
}

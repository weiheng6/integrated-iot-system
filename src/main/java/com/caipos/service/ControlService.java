package com.caipos.service;

import com.caipos.entity.tdengine.ControlRecord;

public interface ControlService {

    /**
     * 发送控制指令
     */
    String sendControlCommand(String deviceId, String command, String param, String operator);

    /**
     * 处理控制指令响应
     */
    void handleControlResponse(String commandId, int status, String result);

    /**
     * 获取控制指令执行结果
     */
    ControlRecord getControlResult(String commandId);
}

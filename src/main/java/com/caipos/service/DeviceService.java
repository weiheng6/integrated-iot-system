package com.caipos.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.caipos.entity.mysql.Device;

import java.util.List;

public interface DeviceService extends IService<Device> {

    /**
     * 检查设备是否在线
     */
    boolean isDeviceOnline(String deviceId);

    /**
     * 更新设备状态
     */
    void updateDeviceStatus(String deviceId, int status);

    /**
     * 获取所有在线设备
     */
    List<Device> getOnlineDevices();

    /**
     * 获取设备最后在线时间
     */
    Long getLastOnlineTime(String deviceId);

    /**
     * 更新设备最后在线时间
     */
    void updateLastOnlineTime(String deviceId);
}

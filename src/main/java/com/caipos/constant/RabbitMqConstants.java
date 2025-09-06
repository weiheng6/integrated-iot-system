package com.caipos.constant;

/**
 * RabbitMQ常量
 */
public class RabbitMqConstants {
    // 交换机名称
    public static final String IOT_EXCHANGE = "iot.exchange";
    
    // 传感器数据路由键
    public static final String SENSOR_DATA_ROUTING_KEY = "sensor.data.#";
    
    // 设备控制路由键
    public static final String DEVICE_CONTROL_ROUTING_KEY = "device.control.#";
    
    // 设备状态路由键
    public static final String DEVICE_STATUS_ROUTING_KEY = "device.status.#";
    
    // 预警信息路由键
    public static final String WARNING_ROUTING_KEY = "warning.#";
    
    // 传感器数据队列
    public static final String SENSOR_DATA_QUEUE = "sensor.data.queue";
    
    // 设备控制队列
    public static final String DEVICE_CONTROL_QUEUE = "device.control.queue";
    
    // 设备状态队列
    public static final String DEVICE_STATUS_QUEUE = "device.status.queue";
    
    // 预警信息队列
    public static final String WARNING_QUEUE = "warning.queue";
}

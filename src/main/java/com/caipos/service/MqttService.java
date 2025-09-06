package com.caipos.service;

import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;

public interface MqttService {

    /**
     * 发布消息
     */
    void publish(String topic, MqttMessage message) throws MqttException;

    /**
     * 订阅主题
     */
    void subscribe(String topic, int qos) throws MqttException;

    /**
     * 取消订阅
     */
    void unsubscribe(String topic) throws MqttException;
}

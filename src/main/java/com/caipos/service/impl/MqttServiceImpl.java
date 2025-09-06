package com.caipos.service.impl;

import com.caipos.service.MqttService;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.stereotype.Service;

@Service
public class MqttServiceImpl implements MqttService {

    private final MqttClient mqttClient;

    public MqttServiceImpl(MqttClient mqttClient) {
        this.mqttClient = mqttClient;
    }

    @Override
    public void publish(String topic, MqttMessage message) throws MqttException {
        if (!mqttClient.isConnected()) {
            mqttClient.reconnect();
        }
        mqttClient.publish(topic, message);
    }

    @Override
    public void subscribe(String topic, int qos) throws MqttException {
        if (!mqttClient.isConnected()) {
            mqttClient.reconnect();
        }
        mqttClient.subscribe(topic, qos);
    }

    @Override
    public void unsubscribe(String topic) throws MqttException {
        if (mqttClient.isConnected()) {
            mqttClient.unsubscribe(topic);
        }
    }
}

package com.caipos.config;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EMQXConfig {

    @Value("${emqx.host}")
    private String host;

    @Value("${emqx.username}")
    private String username;

    @Value("${emqx.password}")
    private String password;

    @Value("${emqx.clientId}")
    private String clientId;

    @Value("${emqx.keepAliveInterval}")
    private int keepAliveInterval;

    @Value("${emqx.connectionTimeout}")
    private int connectionTimeout;

    @Bean
    public MqttClient mqttClient() throws MqttException {
        MqttClient client = new MqttClient(host, clientId, new MemoryPersistence());
        
        MqttConnectOptions options = new MqttConnectOptions();
        options.setUserName(username);
        options.setPassword(password.toCharArray());
        options.setKeepAliveInterval(keepAliveInterval);
        options.setConnectionTimeout(connectionTimeout);
        options.setAutomaticReconnect(true);
        
        client.connect(options);
        return client;
    }
}

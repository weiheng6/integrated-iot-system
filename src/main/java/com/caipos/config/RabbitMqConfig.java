package com.caipos.config;

import com.caipos.constant.RabbitMqConstants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    // 声明交换机
    @Bean
    public TopicExchange iotExchange() {
        return new TopicExchange(RabbitMqConstants.IOT_EXCHANGE, true, false);
    }

    // 传感器数据队列
    @Bean
    public Queue sensorDataQueue() {
        return new Queue(RabbitMqConstants.SENSOR_DATA_QUEUE, true, false, false);
    }

    // 设备控制队列
    @Bean
    public Queue deviceControlQueue() {
        return new Queue(RabbitMqConstants.DEVICE_CONTROL_QUEUE, true, false, false);
    }

    // 设备状态队列
    @Bean
    public Queue deviceStatusQueue() {
        return new Queue(RabbitMqConstants.DEVICE_STATUS_QUEUE, true, false, false);
    }

    // 预警信息队列
    @Bean
    public Queue warningQueue() {
        return new Queue(RabbitMqConstants.WARNING_QUEUE, true, false, false);
    }

    // 绑定传感器数据队列
    @Bean
    public Binding sensorDataBinding(TopicExchange iotExchange, Queue sensorDataQueue) {
        return BindingBuilder.bind(sensorDataQueue)
                .to(iotExchange)
                .with(RabbitMqConstants.SENSOR_DATA_ROUTING_KEY);
    }

    // 绑定设备控制队列
    @Bean
    public Binding deviceControlBinding(TopicExchange iotExchange, Queue deviceControlQueue) {
        return BindingBuilder.bind(deviceControlQueue)
                .to(iotExchange)
                .with(RabbitMqConstants.DEVICE_CONTROL_ROUTING_KEY);
    }

    // 绑定设备状态队列
    @Bean
    public Binding deviceStatusBinding(TopicExchange iotExchange, Queue deviceStatusQueue) {
        return BindingBuilder.bind(deviceStatusQueue)
                .to(iotExchange)
                .with(RabbitMqConstants.DEVICE_STATUS_ROUTING_KEY);
    }

    // 绑定预警信息队列
    @Bean
    public Binding warningBinding(TopicExchange iotExchange, Queue warningQueue) {
        return BindingBuilder.bind(warningQueue)
                .to(iotExchange)
                .with(RabbitMqConstants.WARNING_ROUTING_KEY);
    }
}

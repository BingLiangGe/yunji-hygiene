package com.yunji.common.event;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * @author : peter-zhu
 * @date : 2025/9/26 16:22
 * @description : TODO
 **/
@Component
public class DeviceEventBus {

    private final RabbitTemplate template;

    private final TopicExchange topic;

    private static DeviceEventBus instance;

    public DeviceEventBus(@Lazy RabbitTemplate template, @Lazy TopicExchange topic) {
        this.template = template;
        this.topic = topic;
        DeviceEventBus.instance = this;
    }

    public static void publish(String exchange, String routingKey, Object message) {
        instance.template.convertAndSend(exchange, routingKey, message);
    }

    public static void publish(String routingKey, Object message) {
        publish(instance.topic.getName(), routingKey, message);
    }
}

package com.yunji.system.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2025/9/30 17:01
 * @description : TODO
 **/
@Data
@Component
@ConfigurationProperties(prefix = "rabbitmq")
public class RabbitMQProperties {

    private String exchange;
    private DeadLetter deadLetter;
    private List<QueueConfig> queues;

    @Data
    public static class DeadLetter {
        private String exchange;
        private String queue;
    }

    @Data
    public static class QueueConfig {
        private String name;
        private String routingKey;
    }
}

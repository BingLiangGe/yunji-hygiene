package com.yunji.system.config;

import com.yunji.system.config.properties.RabbitMQProperties;
import org.apache.commons.compress.utils.Lists;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.RetryInterceptorBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.amqp.rabbit.retry.RepublishMessageRecoverer;
import org.springframework.boot.autoconfigure.amqp.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author : peter-zhu
 * @date : 2025/9/26 16:21
 * @description : TODO
 **/
@Configuration
public class RabbitMQConfig {
    @Resource
    private RabbitMQProperties properties;

    @Resource
    private ConfigurableApplicationContext context;

    @Bean
    public TopicExchange deviceExchange() {
        return new TopicExchange(properties.getExchange());
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(properties.getDeadLetter().getExchange());
    }

    @Bean
    public Queue deadLetterQueue() {
        return new Queue(properties.getDeadLetter().getQueue(), true);
    }

    @Bean
    public Binding deadLetterBinding() {
        return BindingBuilder.bind(deadLetterQueue())
                .to(deadLetterExchange())
                .with(properties.getDeadLetter().getQueue());
    }

    @Bean
    public List<Queue> queues(TopicExchange deviceExchange) {
        List<Queue> queueBeans = Lists.newArrayList();
        for (RabbitMQProperties.QueueConfig cfg : properties.getQueues()) {
            Map<String, Object> args = new HashMap<>();
            args.put("x-dead-letter-exchange", properties.getDeadLetter().getExchange());
            args.put("x-dead-letter-routing-key", properties.getDeadLetter().getQueue());
            Queue queue = new Queue(cfg.getName(), true, false, false, args);
            queueBeans.add(queue);
            Binding binding = BindingBuilder.bind(queue)
                    .to(deviceExchange)
                    .with(cfg.getRoutingKey());
            context.getBeanFactory().registerSingleton(toBeanName(cfg.getName()) + "RabbitBind", binding);
        }
        return queueBeans;
    }

    private static String toBeanName(String name) {
        // 替换点号和星号为下划线或驼峰
        String[] parts = name.split("\\.");
        StringBuilder sb = new StringBuilder(parts[0]);
        for (int i = 1; i < parts.length; i++) {
            sb.append(Character.toUpperCase(parts[i].charAt(0)))
                    .append(parts[i].substring(1));
        }
        // *号替换为 "Star"
        return sb.toString().replace("*", "Star");
    }


    @Bean
    public MessageRecoverer messageRecoverer(RabbitTemplate rabbitTemplate, RabbitMQProperties properties) {
        // 超过最大重试次数 → 投递到统一 DLX
        return new RepublishMessageRecoverer(
                rabbitTemplate,
                properties.getDeadLetter().getExchange(),
                properties.getDeadLetter().getQueue()
        );
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            SimpleRabbitListenerContainerFactoryConfigurer configurer,
            MessageRecoverer r) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        configurer.configure(factory, connectionFactory);
        factory.setDefaultRequeueRejected(false);
        factory.setAcknowledgeMode(AcknowledgeMode.AUTO);
        factory.setAdviceChain(RetryInterceptorBuilder.stateless().recoverer(r).build());
        return factory;
    }
}

package com.yunji.common.event.entity;


/**
 * @author : peter-zhu
 * @date : 2024/11/1 14:54
 * @description : TODO
 **/
public class RedissonEvent<T> extends EventData<T> {
    public RedissonEvent(String queueName, T eventData) {
        super(queueName, eventData);
    }

    public RedissonEvent(String eventName, String eventType, String topicName, T eventData) {
        super(eventName, eventType, topicName, eventData);
    }
}

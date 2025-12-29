package com.yunji.common.event;

import com.yunji.common.event.entity.EventData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * @author : peter-zhu
 * @date : 2025/7/8 18:21
 * @description : TODO
 **/
@Component
public class SpringEventPublisher {
    @Autowired
    private ApplicationEventPublisher publisher;

    @Async
    public <T> void publishAsync(EventData<T> event) {
        //System.out.println("异步线程：" + Thread.currentThread().getName());
        publisher.publishEvent(event.getEventData());
    }

    public <T> void publish(EventData<T> event) {
        publisher.publishEvent(event.getEventData());
    }
}

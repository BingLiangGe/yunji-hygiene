package com.yunji.base.event;

import com.google.common.eventbus.AsyncEventBus;
import com.google.common.eventbus.EventBus;
import com.yunji.common.exception.ServiceException;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.Executors;

@Component
public class GuavaEventBus {
    private final EventBus syncBus = new EventBus();
    private final AsyncEventBus asyncBus = new AsyncEventBus(Executors.newCachedThreadPool());
    // 注入所有监听器
    @Resource
    private List<GuavaListener> listeners;
    private static GuavaEventBus instance;

    @PostConstruct
    public void init() {
        instance = this;
        for (GuavaListener listener : listeners) {
            syncBus.register(listener);
            asyncBus.register(listener);
        }
    }

    public void doPost(Object event) {
        syncBus.post(event);
    }

    public void doPostAsync(Object event) {
        asyncBus.post(event);
    }

    public static void post(Object event) {
        ServiceException.throwException(instance == null, "Sync GuavaEventBus not initialized yet");
        instance.doPost(event);
    }

    public static void postAsync(Object event) {
        ServiceException.throwException(instance == null, "Async GuavaEventBus not initialized yet");
        instance.doPostAsync(event);
    }

}

package com.yunji.order.business.delay;

import org.redisson.api.RBlockingDeque;
import org.redisson.api.RBlockingQueue;
import org.redisson.api.RDelayedQueue;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.framework.config
 * @Title: RedissonQueue
 * @Description: redis队列
 * <p>
 * History:
 * Date						Version			Author			Summary
 * ========================================================================
 * 2024-04-20 14:58:27		V1.0			HuaAo		新建类
 */
@Component
public class RedissonQueue {
    private static final Logger logs = LoggerFactory.getLogger(RedissonQueue.class);

    public static boolean stop = false;

    // 订单队列
    public static final String CLOSE_QUEUE = "closeQueue";

    // 解冻队列
    public static final String SCALE_QUEUE = "scaleQueue";

    public static final String DELIVERED_QUEUE = "deliveredQueue";

    // 转账队列
    public static final String TRANSFER_QUEUE = "transferQueue";

    @Value("${expire.ttl.order:300}")
    private Long orderTime;
    @Value("${expire.ttl.scale:1}")
    private Long scaleTime;
    @Value("${expire.ttl.delivered:5}")
    private Long deliveredTime;
    @Value("${expire.ttl.transfer:1}")
    private Long transferTime;

    @Resource
    private RedissonClient client;

    @Resource
    private ThreadPoolTaskExecutor scheduledThreadPoolExecutor; //线程

    @Resource
    private CloseOrderHandler closeOrderHandler;

    @Resource
    private OrderScaleHandler orderScaleHandler;

    @Resource
    private DeliveredHandler deliveredHandler;

    @Resource
    private TransferHandler transferHandler;

    private static Boolean flag = Boolean.FALSE;

    /**
     * @Title closeOrder
     * @Desc 延时关闭订单
     * @Date 2024-04-20 16:17:38.134
     */
    public synchronized void start() {
        if (Boolean.TRUE.equals(flag)) {
            return;
        }
        RBlockingDeque<Long> closeDeque = client.getBlockingDeque(CLOSE_QUEUE);
        scheduledThreadPoolExecutor.execute(new OrderTimer(closeDeque, closeOrderHandler));
        RBlockingDeque<Long> scaleDeque = client.getBlockingDeque(SCALE_QUEUE);
        scheduledThreadPoolExecutor.execute(new OrderTimer(scaleDeque, orderScaleHandler));
        RBlockingDeque<Long> deliveredDeque = client.getBlockingDeque(DELIVERED_QUEUE);
        scheduledThreadPoolExecutor.execute(new OrderTimer(deliveredDeque, deliveredHandler));
        RBlockingDeque<Long> transferQueue = client.getBlockingDeque(TRANSFER_QUEUE);
        scheduledThreadPoolExecutor.execute(new OrderTimer(transferQueue, transferHandler));
        flag = Boolean.TRUE;
    }

    private class OrderTimer implements Runnable {
        RBlockingDeque<Long> blockingDeque;
        BusinessHandler instance;

        public OrderTimer(RBlockingDeque<Long> blockingDeque, BusinessHandler instance) {
            this.blockingDeque = blockingDeque;
            this.instance = instance;
        }

        @Override
        public void run() {
            while (!stop) {
                try {
                    Long orderId = blockingDeque.take();
                    scheduledThreadPoolExecutor.execute(new OrderTask(orderId, instance));
                } catch (Exception e) {
                    logs.error("Redisson 已停机:{}", e.getMessage(), e);
                    Thread.currentThread().interrupt();
                    System.exit(1);
                }
            }
        }
    }

    private static class OrderTask implements Runnable {
        Long orderId;
        BusinessHandler instance;

        public OrderTask(Long orderId, BusinessHandler instance) {
            this.orderId = orderId;
            this.instance = instance;
        }

        @Override
        public void run() {
            instance.process(orderId);
        }
    }

    /**
     * @Title setOrderQueue
     * @Desc 设置订单延时关闭队列
     * @Date 2024-04-25 15:28:36.743
     */
    public void setCancelQueue(Long orderId) {
        //阻塞队列
        RBlockingQueue<Long> blockingQueue = client.getBlockingQueue(CLOSE_QUEUE);
        //延迟队列
        RDelayedQueue<Long> delayedQueue = client.getDelayedQueue(blockingQueue);

        delayedQueue.offer(orderId, orderTime, TimeUnit.SECONDS);
    }

    /**
     * @Title setScaleQueue
     * @Desc 设置订单延时解冻队列
     * @Date 2024-04-25 15:27:59.989
     */
    public void setScaleQueue(Long orderId) {
        RBlockingQueue<Long> blockingQueue = client.getBlockingQueue(SCALE_QUEUE);
        RDelayedQueue<Long> delayedQueue = client.getDelayedQueue(blockingQueue);
        delayedQueue.offer(orderId, scaleTime, TimeUnit.MINUTES);
    }

    /**
     * @Title setDeliveredQueue
     * @Desc 设置订单延时发货队列
     * @Date 2024-04-25 15:27:22.434
     */
    public void setDeliveredQueue(Long orderId) {
        RBlockingQueue<Long> blockingQueue = client.getBlockingQueue(DELIVERED_QUEUE);
        RDelayedQueue<Long> delayedQueue = client.getDelayedQueue(blockingQueue);
        delayedQueue.offer(orderId, deliveredTime, TimeUnit.SECONDS);
    }

    public void setTransferQueue(Long payoutId) {
        RBlockingQueue<Long> blockingQueue = client.getBlockingQueue(TRANSFER_QUEUE);
        RDelayedQueue<Long> delayedQueue = client.getDelayedQueue(blockingQueue);
        delayedQueue.offer(payoutId, transferTime, TimeUnit.MINUTES);
    }
}
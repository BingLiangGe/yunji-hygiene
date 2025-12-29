package com.yunji.system.context;

import com.yunji.common.cache.RedisCache;
import com.yunji.common.constant.CacheCode;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;


/**
 * @author : peter-zhu
 * @date : 2024/10/22 14:50
 * @description : TODO
 **/
@Component
public class SystemUtil {

    public static RedisCache redisCache;


    public static ThreadPoolTaskExecutor springThreadPool;

    public static RedissonClient redisson;

    @Autowired
    protected void setRedisson(RedissonClient redisson) {
        SystemUtil.redisson = redisson;
    }

    @Autowired
    protected void setThreadPoolTaskExecutor(ThreadPoolTaskExecutor springThreadPool) {
        SystemUtil.springThreadPool = springThreadPool;
    }

    public static ThreadPoolTaskExecutor springThreadPool() {
        return springThreadPool;
    }

    @Autowired
    protected void setRedisCache(RedisCache redisCache) {
        SystemUtil.redisCache = redisCache;
    }

    public static RedisCache redisCache() {
        return redisCache;
    }

    public static Long getIncrementKey(String key) {
        return getIncrementKey(key, 60, TimeUnit.SECONDS);
    }

    public static Long getIncrementKey(String key, Integer time, TimeUnit timeUnit) {
        RAtomicLong atomicLong = redisson.getAtomicLong(CacheCode.NUM_INCREMENT + key);
        atomicLong.expire(time, timeUnit);
        return atomicLong.incrementAndGet();
    }

    public static Long getDecrementKey(String key, Integer time, TimeUnit timeUnit) {
        RAtomicLong atomicLong = redisson.getAtomicLong(CacheCode.NUM_INCREMENT + key);
        atomicLong.expire(time, timeUnit); // 可选：重置过期时间
        return atomicLong.decrementAndGet(); // 返回递减后的值
    }

    public static Long getCurrentValue(String key) {
        RAtomicLong atomicLong = redisson.getAtomicLong(CacheCode.NUM_INCREMENT + key);
        return atomicLong.get(); // 仅获取值，不修改
    }
}

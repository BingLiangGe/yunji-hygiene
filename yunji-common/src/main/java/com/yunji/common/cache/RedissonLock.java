package com.yunji.common.cache;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.common.lock
 * @Title: RedissonLock
 * @Description: redis分布式锁
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-04-11 16:35:34      V1.0        HuaAo       新建类
 */
//@Component
//public class RedissonLock
//{
//    private static final Logger logs = LoggerFactory.getLogger(RedissonLock.class);
//
//    @Resource
//    private RedissonClient client;
//
//    @Resource
//    private RedisTemplate<String, Object> redisTemplate;
//
//    /**
//     * @Title	getLock
//     * @Desc	获取锁信息
//     * @Date	2024-04-11 17:58:51
//     * @Param	lockName 锁名称
//     * @return	RLock 锁信息
//     */
//    public RLock getLock(String lockName)
//    {
//        return client.getLock(lockName);
//    }
//
//    /**
//     * @Title	tryLock
//     * @Desc	尝试加锁
//     * @Date	2024-04-11 16:45:55
//     * @Param	lockName 锁名称
//     * @Param	leaseTime 失效时间 单位秒
//     * @return	boolean true 获取成功 false 获取失败
//     */
//    public boolean tryLock(String lockName, long leaseTime)
//    {
//        return tryLock(lockName, 0, leaseTime);
//    }
//
//
//    /**
//     * @Title	tryLock
//     * @Desc	尝试加锁
//     * @Date	2024-04-11 16:43:13
//     * @Param	lockName 锁名称
//     * @Param	waitTime 等待时间 单位秒
//     * @Param	leaseTime 失效时间 单位秒
//     * @return	boolean true 获取成功 false 获取失败
//     */
//    public boolean tryLock(String lockName, long waitTime, long leaseTime)
//    {
//        RLock lock = getLock(lockName);
//        boolean result = false;
//        try
//        {
//            result = lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS);
//            if (result)
//            {
//                logs.info("获取锁成功,lockName:【{}】", lockName);
//            }
//            else
//            {
//                logs.info("获取锁失败,lockName:【{}】", lockName);
//            }
//        }
//        catch (InterruptedException e)
//        {
//            logs.error("获取锁异常,lockName:【{}】" + lockName, e);
//        }
//        return result;
//    }
//
//    /**
//     * @Title	fairLock
//     * @Desc	获取公平锁
//     * @Date	2024-04-11 16:40:40
//     * @Param	lockName 锁名称
//     * @Param	leaseTime 失效时间
//     * @Param	leaseUnit 时间单位
//     * @return	boolean
//     */
//    public boolean fairLock(String lockName, int leaseTime, TimeUnit leaseUnit)
//    {
//        RLock fairLock = client.getFairLock(lockName);
//        try
//        {
//            boolean existKey = existKey(lockName);
//            // 已经存在了，就直接返回
//            if (existKey) { return false; }
//
//            return fairLock.tryLock(3, leaseTime, leaseUnit);
//        }
//        catch (InterruptedException e)
//        {
//            e.printStackTrace();
//        }
//        return false;
//    }
//
//    public boolean existKey(String key)
//    {
//        return redisTemplate.hasKey(key);
//    }
//
//    /**
//     * @Title	lock
//     * @Desc	设置锁,永久有效
//     * @Date	2024-04-11 16:39:22
//     * @Param	lockName 锁名称
//     * @return	RLock 锁信息
//     */
//    public RLock lock(String lockName)
//    {
//        RLock lock = getLock(lockName);
//        lock.lock();
//        return lock;
//    }
//
//    /**
//     * @Title	lock
//     * @Desc	设置锁,设置失效时间 单位秒
//     * @Date	2024-04-11 16:37:41
//     * @Param	lockName 锁名称
//     * @Param	leaseTime 失效时间
//     * @return	RLock 锁信息
//     */
//    public RLock lock(String lockName, long leaseTime)
//    {
//        RLock lock = getLock(lockName);
//        lock.lock(leaseTime, TimeUnit.SECONDS);
//        return lock;
//    }
//
//
//    /**
//     * @Title	unlock
//     * @Desc	解锁
//     * @Date	2024-04-11 16:37:09
//     * @Param	lockName 锁名称
//     */
//    public void unlock(String lockName)
//    {
//        try
//        {
//            client.getLock(lockName).unlock();
//        }
//        catch (Exception e)
//        {
//            logs.error("解锁异常,lockName:【{}】", lockName, e);
//        }
//    }
//}

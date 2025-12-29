package com.yunji.web.pc.system.monitor;

import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.constant.CacheCode;
import com.yunji.common.model.domain.SysCacheDO;
import com.yunji.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 缓存监控
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/monitor/cache")
public class CacheController {
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private static final List<SysCacheDO> caches = new ArrayList<>();

    {
        caches.add(new SysCacheDO(CacheCode.AUTH_TOKEN_KEY, "用户信息"));
        caches.add(new SysCacheDO(CacheCode.SYS_CONFIG_KEY, "配置信息"));
        caches.add(new SysCacheDO(CacheCode.SYS_DICT_KEY, "数据字典"));
        caches.add(new SysCacheDO(CacheCode.CAPTCHA_CODE_KEY, "验证码"));
        caches.add(new SysCacheDO(CacheCode.REPEAT_SUBMIT_KEY, "防重提交"));
        caches.add(new SysCacheDO(CacheCode.RATE_LIMIT_KEY, "限流处理"));
        caches.add(new SysCacheDO(CacheCode.PWD_ERR_CNT_KEY, "密码错误次数"));
    }

    //@PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @GetMapping()
    public Response<Map<String, Object>> getInfo() throws Exception {
        Properties info = (Properties) redisTemplate.execute((RedisCallback<Object>) connection -> connection.info());
        Properties commandStats = (Properties) redisTemplate.execute((RedisCallback<Object>) connection -> connection.info("commandstats"));
        Object dbSize = redisTemplate.execute((RedisCallback<Object>) connection -> connection.dbSize());

        Map<String, Object> result = new HashMap<>(3);
        result.put("info", info);
        result.put("dbSize", dbSize);

        List<Map<String, String>> pieList = new ArrayList<>();
        commandStats.stringPropertyNames().forEach(key -> {
            Map<String, String> data = new HashMap<>(2);
            String property = commandStats.getProperty(key);
            data.put("name", StringUtils.removeStart(key, "cmdstat_"));
            data.put("value", StringUtils.substringBetween(property, "calls=", ",usec"));
            pieList.add(data);
        });
        result.put("commandStats", pieList);
        return ResponseHelper.success(result);
    }

    //@PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @GetMapping("/getNames")
    public Response<List<SysCacheDO>> cache() {
        return ResponseHelper.success(caches);
    }

    //@PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @GetMapping("/getKeys/{cacheName}")
    public Response<Set<String>> getCacheKeys(@PathVariable String cacheName) {
        Set<String> cacheKeys = redisTemplate.keys(cacheName + "*");
        return ResponseHelper.success(cacheKeys);
    }

    //@PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @GetMapping("/getValue/{cacheName}/{cacheKey}")
    public Response<SysCacheDO> getCacheValue(@PathVariable String cacheName, @PathVariable String cacheKey) {
        String cacheValue = redisTemplate.opsForValue().get(cacheKey);
        SysCacheDO sysCache = new SysCacheDO(cacheName, cacheKey, cacheValue);
        return ResponseHelper.success(sysCache);
    }

    //@PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @DeleteMapping("/clearCacheName/{cacheName}")
    public Response<String> clearCacheName(@PathVariable String cacheName) {
        Collection<String> cacheKeys = redisTemplate.keys(cacheName + "*");
        redisTemplate.delete(cacheKeys);
        return ResponseHelper.success();
    }

    //@PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @DeleteMapping("/clearCacheKey/{cacheKey}")
    public Response<String> clearCacheKey(@PathVariable String cacheKey) {
        redisTemplate.delete(cacheKey);
        return ResponseHelper.success();
    }

    //@PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @DeleteMapping("/clearCacheAll")
    public Response<String> clearCacheAll() {
        Collection<String> cacheKeys = redisTemplate.keys("*");
        redisTemplate.delete(cacheKeys);
        return ResponseHelper.success();
    }
}

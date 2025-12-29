package com.yunji.common.utils.uuid;

import com.yunji.common.cache.RedisCache;
import junit.framework.TestCase;

import javax.annotation.Resource;

public class UUIDUtilsTest extends TestCase {

    @Resource
    RedisCache redisCache;

    public void testQuickUUID() {
        for (int i = 0; i < 10; i++) {
            String uuid = UUIDUtils.quickUUID();
            System.out.println(uuid);
        }
    }

    public void testRandomUUID() {
        for (int i = 0; i < 10; i++) {
            String uuid = UUIDUtils.rapidUUID();
            System.out.println(uuid);
        }
    }

    public void testSimpleUUID() {
        for (int i = 0; i < 10; i++) {
            String uuid = UUIDUtils.simpleUUID();
            System.out.println(uuid);
        }
    }

    public void testFastUUID() {
        for (int i = 0; i < 10; i++) {
            String uuid = UUIDUtils.fastUUID();
            System.out.println(uuid);
        }
    }

    public void testRapidUUID() {
        for (int i = 0; i < 10; i++) {
            String uuid = UUIDUtils.rapidUUID();
            System.out.println(uuid);
        }
    }

    public void testCommonUUID() {
        for (int i = 0; i < 10; i++) {
            String uuid = UUIDUtils.commonUUID();
            System.out.println(uuid);
        }
    }

    public void testUploadUUID() {
        for (int i = 0; i < 10; i++) {
            String uuid = UUIDUtils.uploadUUID();
            System.out.println(uuid);
        }
    }

    public void testTestCommonUUID() {
    }

    public void testSss() {

    }
}
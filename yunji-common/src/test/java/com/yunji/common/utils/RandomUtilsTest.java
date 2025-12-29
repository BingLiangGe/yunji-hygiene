package com.yunji.common.utils;

import junit.framework.TestCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RandomUtilsTest extends TestCase {
    private static final Logger logs = LoggerFactory.getLogger(RandomUtils.class);

    public void testNextCode() {
        long time = System.currentTimeMillis();
        File file = new File("D:\\文件\\xxxx.txt");
        try {
            // 多线程生产1000000
            ExecutorService service = Executors.newFixedThreadPool(10);
            CountDownLatch latch = new CountDownLatch(100);
            FileWriter write = new FileWriter(file);
            for (int index = 0; index < 100; index++) {
                service.execute(() -> {
                    try {
                        for (int i = 0; i < 10000; i++) {
                            String uuid = RandomUtils.nextCode();
                            try {
                                write.write("\n");
                                write.write(uuid);
                                write.flush();
                            } catch (IOException e) {
                                logs.error("输出失败", e);
                            }
                        }
                    } finally {
                        latch.countDown();
                    }
                });
            }
            latch.await();
            logs.info("生产1000000个耗时【{}ms】", (System.currentTimeMillis() - time));
        } catch (Exception e) {
            logs.error("生成失败", e);
        }

        assertTrue(file.exists());
    }
}
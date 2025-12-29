package com.yunji.web.test;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * @author : peter-zhu
 * @date : 2025/7/8 17:42
 * @description : TODO
 **/
@Service
public class TestService {
    @Async
    public void async() {
        System.out.println(Thread.currentThread().getName());
    }
}

package com.luke.sentry.server;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.luke.sentry")
@MapperScan("com.luke.sentry.storage.repository.mapper")
public class Application {

    public static void main(String[] args) {
        System.setProperty("java.util.concurrent.ForkJoinPool.common.parallelism", "20");
        SpringApplication.run(Application.class, args);
    }
}

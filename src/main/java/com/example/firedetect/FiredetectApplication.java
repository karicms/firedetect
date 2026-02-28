package com.example.firedetect;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@MapperScan("com.example.firedetect.mapper")
@SpringBootApplication
@EnableAsync  // 启用异步方法
public class FiredetectApplication {

    public static void main(String[] args) {
        SpringApplication.run(FiredetectApplication.class, args);
    }

}

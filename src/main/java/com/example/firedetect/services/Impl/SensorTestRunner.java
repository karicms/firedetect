//package com.example.firedetect.services.Impl;
//
//
//import com.example.firedetect.services.Impl.SensorClientManager;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.boot.ApplicationArguments;
//import org.springframework.boot.ApplicationRunner;
//import org.springframework.stereotype.Component;
//
//@Component
//public class SensorTestRunner implements ApplicationRunner {
//    private static final Logger logger = LoggerFactory.getLogger(SensorTestRunner.class);
//    private final SensorClientManager manager;
//
//    public SensorTestRunner(SensorClientManager manager) {
//        this.manager = manager;
//    }
//
//    @Override
//    public void run(ApplicationArguments args) {
//        String host = "192.168.1.80";
//        int port = 10123;
//        try {
//            logger.info("尝试连接传感器 {}:{}", host, port);
//            manager.startSensor(host, port);
//            logger.info("启动监听完成");
//        } catch (Exception e) {
//            // 只打印日志，不抛出，保证 Spring Boot 能继续启动
//            logger.error("启动传感器连接失败，不影响主程序启动：{}:{}", host, port, e);
//        }
//    }
//}

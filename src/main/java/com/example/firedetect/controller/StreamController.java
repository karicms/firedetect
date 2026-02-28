package com.example.firedetect.controller;

import com.example.firedetect.result.Result;
import com.example.firedetect.services.Impl.RecordPush;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.scheduling.annotation.Async;

import java.util.concurrent.CompletableFuture;

@Slf4j
@RestController
@RequestMapping("/firedetect/stream")
public class StreamController {

    @Autowired // 注入 RecordPush 实例
    private RecordPush recordPush;

    /**
     * 异步推流方法
     */
    @Async
    public CompletableFuture<Integer> startStreamAsync(String streamUrl) {
        return CompletableFuture.supplyAsync(() -> recordPush.Push(streamUrl));  // 推流操作
    }

    /**
     * 获取视频流并异步推送
     */
    @GetMapping("/video-stream")
    public Result getVideoStream(@RequestParam String ip,
                                 @RequestParam(required = false) String username,
                                 @RequestParam(required = false) String password) {
        String streamUrl = "rtsp://" + (username != null ? username + ":" + password + "@" : "") + ip + "/0/main";
        log.info("Received camera IP: {}", username + ":" + password + "@" + ip);
        log.info("Preparing to push stream with URL: {}", streamUrl);

        try {
            // 异步推流
            CompletableFuture<Integer> future = startStreamAsync(streamUrl);

            // 此处不阻塞等待异步结果，可以通过其他方式通知用户推流是否成功，如回调或其他机制
            future.whenComplete((state, exception) -> {
                if (exception != null) {
                    log.error("Error while pushing stream: {}", exception.getMessage(), exception);
                }
                if (state == 1) {
                    log.info("Video stream successfully started for camera: {}", username);
                } else {
                    log.error("Failed to start video stream for camera: {}", username);
                }
            });

            return Result.success("Stream is being processed...");  // 返回流式处理中的提示信息

        } catch (Exception e) {
            log.error("Exception occurred while starting video stream: {}", e.getMessage(), e);
            return Result.fail();  // 更详细的错误信息
        }
    }
}

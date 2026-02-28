package com.example.firedetect.controller;

import com.example.firedetect.entity.Video;
import com.example.firedetect.result.Result;
import com.example.firedetect.services.Impl.StreamManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/firedetect/api/stream")
public class StreamController1 {
    @Autowired
    private StreamManager streamManager;

//    @PostMapping("/start")
    @GetMapping(value = "/video", produces = "multipart/x-mixed-replace;boundary=frame")
    public ResponseEntity<String> startStreaming(@RequestBody Video video, HttpServletResponse response) {
        if (streamManager.isRepeat(video.getId())) {
            return ResponseEntity.ok("114514");
        }

//        String cameraId=video.getId();
//        String cameraIp=video.getIp();

        String rtspUrl = "rtsp://admin:123456@" + video.getIp() + "/0/main"; // 根据实际路径调整

//        String rtspUrl2 = "rtsp://admin:123456@" + cameraIp + "/1/main";
//        Result success = streamManager.startStream(cameraId, rtspUrl);
//        Result success2= streamManager.startStream(cameraId, rtspUrl2);
//        int code = streamManager.startStream(cameraId, rtspUrl).code;
//        int code2= success2.code;
        if (streamManager.startStream(video.getId(), rtspUrl).code==200){
            return ResponseEntity.ok("推流启动成功");
        }
//        return ResponseEntity.status(HttpStatus.CONFLICT)
//                .body("摄像头" + cameraId + "已在推流");


        response.setContentType("multipart/x-mixed-replace;boundary=frame");
        try {
            OutputStream out = response.getOutputStream();

            while (true) {
                byte[] frame = StreamManager.data;
                out.write(("--frame\r\n" +
                        "Content-Type: image/jpeg\r\n" +
                        "Content-Length: " + frame.length + "\r\n\r\n").getBytes());
                out.write(frame);
                out.write("\r\n".getBytes());
                out.flush();

                Thread.sleep(1); // 控制帧率
            }

        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    @PostMapping("/startred")
    public ResponseEntity<String> startStreamingred(@RequestBody Video video) throws IOException, InterruptedException {
        String cameraId=video.getId()+"red";
        String cameraIp=video.getIp();
        String rtspUrl = "rtsp://admin:123456@" + cameraIp + "/1/main"; // 根据实际路径调整
        Result success = streamManager.startred(cameraId, rtspUrl);
        int code = success.code;
        if (code==200){
            return ResponseEntity.ok("红外推流启动成功");
        }
        else {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("红外摄像头" + cameraId + "已在推流");
        }
    }

    /**
     * 停止推流
     */
    @PostMapping("/stop")
    public ResponseEntity<String> stopStreaming(@RequestBody String cameraId) {
        streamManager.stopStream(cameraId);
        return ResponseEntity.ok("推流已停止");
    }

    /**
     * 获取所有活动流
     */
    @GetMapping("/active")
    public ResponseEntity<List<String>> getActiveStreams() {
        List<String> activeIds = streamManager.getActiveCameraIds();
        return ResponseEntity.ok(activeIds);
    }
}


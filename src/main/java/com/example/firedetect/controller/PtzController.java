package com.example.firedetect.controller;

// PtzController.java —— 前端请求入口


import com.example.firedetect.request.MoveRequest;
import com.example.firedetect.request.MoveRequest;
import com.example.firedetect.services.Impl.PtzManagerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/firedetect/api/ptz")
public class PtzController {
    @Autowired // 这里使用@Autowired注入PtzManagerService
    private PtzManagerService ptzManager;

    @PostMapping("/move")
    public ResponseEntity<String> move(@RequestBody MoveRequest req) {
        try {
            ptzManager.move(req.getHost(), req.getDirection());
            return ResponseEntity.ok("指令已发送");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("发送失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/disconnect")
    public ResponseEntity<String> disconnect(@RequestParam String host) {
        try {
            ptzManager.disconnectOne(host);
            return ResponseEntity.ok("已断开连接");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("断开失败：" + e.getMessage());
        }
    }
}


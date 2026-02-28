package com.example.firedetect.controller;

import com.example.firedetect.entity.SensorData1;
import com.example.firedetect.request.MoveRequest;
import com.example.firedetect.request.sensorrequest;
import com.example.firedetect.services.Impl.SensorClientManager;
import com.example.firedetect.services.Impl.SensorDataCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/firedetect/api/sensor")
public class SensorDataController {

    private final SensorDataCache cache;
    private final SensorClientManager manager;

    @Value("${sensor.port}")
    private int port;

    // 单一构造器注入两个依赖
    public SensorDataController(SensorDataCache cache,
                                SensorClientManager manager) {
        this.cache = cache;
        this.manager = manager;
    }

    /**
     * 启动某个传感器连接
     * POST /api/sensor/start?host=192.168.1.19&port=6000
     */
    @PostMapping("/start")
    public ResponseEntity<String> start(@RequestBody sensorrequest request) {
        try {
            String host = request.getHost();
            manager.startSensor(host, port);
            return ResponseEntity.ok("已启动 " + host + ":" + port);
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body("启动失败：" + e.getMessage());
        }
    }

    /**
     * 停止某个传感器连接
     * POST /api/sensor/stop?host=192.168.1.19&port=6000
     */
    @PostMapping("/stop")
    public ResponseEntity<String> stop(@RequestBody sensorrequest request) {
        String host = request.getHost();
        manager.stopSensor(host, port);
        return ResponseEntity.ok("已停止 " + host + ":" + port);
    }

    /**
     * 根据 sensor IP 获取最新一条数据
     * GET /api/sensor/latest?host=192.168.1.19
     */
    @GetMapping("/latest")
    public ResponseEntity<SensorData1> getLatest(@RequestParam String host) {
        SensorData1 data = cache.getData(host);
        if (data == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(data);
    }

    /**
     * 列出所有在线 sensor IP
     * GET /api/sensor/hosts
     */
    @GetMapping("/hosts")
    public ResponseEntity<Set<String>> getHosts() {
        return ResponseEntity.ok(cache.getAllHosts());
    }
}
package com.example.firedetect.controller;


import com.example.firedetect.entity.GlobalTemperatureResponse;
import com.example.firedetect.services.Impl.DeviceMeasurementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("firedetect/temperature")
public class TemperatureController {

    private static final Logger logger = LoggerFactory.getLogger(TemperatureController.class);

    private final DeviceMeasurementService deviceMeasurementService;

    public TemperatureController(DeviceMeasurementService deviceMeasurementService) {
        this.deviceMeasurementService = deviceMeasurementService;
    }

    /**
     * 获取热成像设备的最高温度。
     * 示例请求: GET /api/v1/thermal/highest-temperature?deviceIp=YOUR_DEVICE_IP&username=YOUR_USERNAME&password=YOUR_PASSWORD
     *
     * @param deviceIp 热成像设备的IP地址
     * @return 包含最高温度的响应，或错误信息
     */
    @GetMapping("/highest-temperature")
    public ResponseEntity<?> getHighestTemperature(@RequestParam String deviceIp) {
        try {
            GlobalTemperatureResponse highestTemp = deviceMeasurementService.getHighestTemperature(deviceIp);
            return ResponseEntity.ok(highestTemp);
        } catch (RuntimeException e) {
            logger.error("Error getting highest temperature: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to retrieve highest temperature: " + e.getMessage());
        }
    }
}
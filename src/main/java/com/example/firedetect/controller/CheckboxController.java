//package com.example.firedetect.controller;
//
//import com.example.firedetect.entity.Camera;
//import com.example.firedetect.request.checkbox;
//import com.example.firedetect.request.checkbox;
//import com.example.firedetect.entity.CameraType;
//import com.example.firedetect.result.Result;
//import com.example.firedetect.services.CameraService;
////import com.example.firedetect.services.SensorService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//import java.util.List;
//
//@Slf4j
//@RestController
//@RequestMapping("/api/checkboxes")
//public class CheckboxController {
//
//    @Autowired
//    private CameraService cameraService;
//
//    @Autowired
//   // private SensorService sensorService;
//
//    // 获取所有摄像头和传感器IP
//    @GetMapping
//    public Result getCheckboxInfo(@RequestBody checkbox request) {
//        try {
//
//            // 获取 RGB 摄像头 IP 列表
//            Camera camera = cameraService.getCameraById(request.getId());
//            // 获取红外摄像头 IP 列表
//            List<String> infraredIps = cameraService.getCameraIpsByType(CameraType.INFRARED);
//            // 获取传感器 IP（假设有传感器服务）
//            List<String> sensorIps = sensorService.getAllSensorIps();
//
//            checkbox response = new checkbox()
//                    .setRGBIPs(rgbIps)
//                    .setIFRAIPs(infraredIps)
//                    .setSensorIPs(sensorIps);
//
//            return Result.success(response);
//        } catch (Exception e) {
//            log.error("Failed to get checkbox info: {}", e.getMessage());
//            return Result.error(500, "Internal server error");
//        }
//    }
//}
package com.example.firedetect.request;

import com.example.firedetect.entity.Camera;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CameraRequest {
    private Long id;
    private String rgbIp; // 驼峰命名，与实体类字段名一致
    private String ifraIp;
    private String sensorIp;

    public Camera toEntity() {
        Camera camera = new Camera();
        camera.setId(this.id);
        camera.setRgbIp(this.rgbIp);
        camera.setIfraIp(this.ifraIp);
        camera.setSensorIp(this.sensorIp);
        return camera;
    }
}
//    // DTO 转 Entity 的便捷方法
//    public Camera toEntity() {
//        Camera camera = new Camera();
//        camera.setIpAddress(ipAddress);
//        camera.setCameraType(cameraType);
//        return camera;
//    }
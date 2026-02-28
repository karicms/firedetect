package com.example.firedetect.controller;

import com.example.firedetect.entity.Camera;
import com.example.firedetect.request.CameraRequest;
import com.example.firedetect.request.CameraUpdateRequest;
import com.example.firedetect.result.Result;
import com.example.firedetect.services.CameraService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("firedetect/api")
public class CameraController {

    @Autowired
    private CameraService cameraService;

    // 创建摄像头（接收 JSON 请求体）
    @PostMapping("/addcamera")
    public Result createCamera(@RequestBody @Valid CameraRequest request) {
        try {
            log.info(
                    "Creating camera with id:{},RGB IP: {}, IFRA IP: {}, Sensor IP: {}",
                    request.getId(),
                    request.getRgbIp(),  // 确保与 DTO 字段名一致
                    request.getIfraIp(),
                    request.getSensorIp()
            );
            cameraService.registerCamera(request.toEntity());
            return Result.success("Camera created successfully");
        } catch (Exception e) {
            log.error("Create camera failed: {}", e.getMessage());
            return Result.error(500, "Internal server error");
        }
    }

    // 获取摄像头详情（通过ID）
    @GetMapping("getcamera/{id}")
    public Result getCameraById(@PathVariable @NotNull Long id) {
        try {
            log.info("Fetching camera by ID: {}", id);
            Camera camera = cameraService.getCameraById(id);
            return camera != null ?
                    Result.success(camera) :
                    Result.error(404, "Camera not found");
        } catch (Exception e) {
            log.error("Get camera failed: {}", e.getMessage());
            return Result.error(500, "Internal server error");
        }
    }

    // 更新摄像头信息（全量更新）
    @PutMapping("updata/{id}")
    public Result updateCamera(
            @PathVariable Long id,
            @RequestBody @Valid CameraUpdateRequest request
    ) {
        try {
            log.info("Updating camera ID: {}", id);
            Camera camera= cameraService.getCameraById(id);
            if (camera == null) {
                return Result.error(404, "Camera not found");
            }
            if(request.getRgbIpAddress() != null) {
                camera.setRgbIp(request.getRgbIpAddress());
            }
            if(request.getIfraIpAddress() != null) {
                camera.setIfraIp(request.getIfraIpAddress());
            }
            if(request.getSensorIpAddress() != null) {
                camera.setSensorIp(request.getSensorIpAddress());
            }

            cameraService.updateCamera(camera);
            return Result.success("Camera updated successfully");
        } catch (IllegalArgumentException e) {
            return Result.error(400, e.getMessage());
        } catch (Exception e) {
            log.error("Update failed: {}", e.getMessage());
            return Result.error(500, "Internal server error");
        }
    }

    // 删除摄像头
    @DeleteMapping("delete/{id}")
    public Result deleteCamera(@PathVariable Long id) {
        try {
            log.info("Deleting camera ID: {}", id);
            cameraService.deleteCamera(id);
            return Result.success("Camera deleted");
        } catch (Exception e) {
            log.error("Delete failed: {}", e.getMessage());
            return Result.error(500, "Internal server error");
        }
    }

    // 获取所有摄像头（分页查询示例）
    @GetMapping("/allcameras")
    public Result getAllCameras(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size
    ) {
        try {
            log.info("Fetching all cameras, page: {}, size: {}", page, size);
            List<Camera> cameras = cameraService.getAllCameras();
            return Result.success(cameras);
        } catch (Exception e) {
            log.error("Fetch all failed: {}", e.getMessage());
            return Result.error(500, "Internal server error");
        }
    }

//    // 根据类型查询摄像头
//    @GetMapping("/type/{type}")
//    public Result getByType(@PathVariable CameraType type) {
//        try {
//            log.info("Fetching cameras by type: {}", type);
//            List<Camera> cameras = cameraService.getCamerasByType(type);
//            return cameras.isEmpty() ?
//                    Result.error(404, "No cameras found") :
//                    Result.success(cameras);
//        } catch (Exception e) {
//            log.error("Type query failed: {}", e.getMessage());
//            return Result.error(500, "Internal server error");
//        }
//    }

//    // DTO 定义（内部静态类）
//    public record CameraRequest(
//            @NotNull String ipAddress,
//            @NotNull CameraType cameraType
//    ) {}
//
//    public record CameraUpdateRequest(
//            String newIpAddress,
//            CameraType newType
//    ) {}
}
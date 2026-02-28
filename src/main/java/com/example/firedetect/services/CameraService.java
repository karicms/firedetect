// CameraService.java
package com.example.firedetect.services;

import com.example.firedetect.entity.Camera;
import java.util.List;

public interface CameraService {

    Camera findCameraByAnyIp(String ip);

    boolean updateCamera(Camera camera);

    boolean registerCamera(Camera camera);

    List<Camera> getAllCameras();

    boolean deleteCamera(Long id);

    Camera findByRgbIp(String ip);


    Camera getCameraById(Long id);
}
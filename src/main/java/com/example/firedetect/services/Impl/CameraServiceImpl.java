// CameraServiceImpl.java
package com.example.firedetect.services.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.firedetect.entity.Camera;
import com.example.firedetect.mapper.CameraMapper;
import com.example.firedetect.services.CameraService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CameraServiceImpl implements CameraService {

    private final CameraMapper cameraMapper;

    @Override
    public Camera findCameraByAnyIp(String ip) {
        return cameraMapper.selectByCompositeIp(ip);  // 复合查询
    }

    @Override
    @Transactional
    public boolean updateCamera(Camera camera) {
        Camera existing = cameraMapper.selectById(camera.getId());
        if (existing != null) {
            camera.setCreatedAt(existing.getCreatedAt());
        }
        camera.setUpdatedAt(new Date());
        return cameraMapper.updateCameraStatus(camera) > 0;
    }

    @Override
    @Transactional // 事务注解
    public boolean registerCamera(Camera camera) {
        validateUniqueIps(camera); // 检查IP冲突
        initTimestamps(camera); // 初始化时间戳
        return cameraMapper.insert(camera) > 0; // 插入成功返回大于0
    }

    @Override
    public List<Camera> getAllCameras() {
        return cameraMapper.selectList(new QueryWrapper<Camera>().orderByDesc("created_at")); // 按创建时间降序查询所有摄像头
    }

    @Override
    @Transactional
    public boolean deleteCamera(Long id) {
       if (cameraMapper.deleteById(id))
       {
           return true;
       }// 删除成功返回大于0
         return false;
    }

    @Override
    public Camera findByRgbIp(String ip) {
        return cameraMapper.selectOne(new QueryWrapper<Camera>().eq("rgb_ip", ip));
    }

    @Override
    public Camera getCameraById(Long id) {
        return cameraMapper.selectById(id);
    }

    // 私有方法封装
    private void validateUniqueIps(Camera camera) {
        if (cameraMapper.selectByCompositeIp(camera.getRgbIp()) != null) {
            throw new RuntimeException("RGB IP冲突: " + camera.getRgbIp());
        }
        if (cameraMapper.selectByCompositeIp(camera.getIfraIp()) != null) {
            throw new RuntimeException("红外IP冲突: " + camera.getIfraIp());
        }
        if (cameraMapper.selectByCompositeIp(camera.getSensorIp()) != null) {
            throw new RuntimeException("传感器IP冲突: " + camera.getSensorIp());
        }
    }

    private void initTimestamps(Camera camera) {
        Date now = new Date();
        camera.setCreatedAt(now);
        camera.setUpdatedAt(now);
    }
}
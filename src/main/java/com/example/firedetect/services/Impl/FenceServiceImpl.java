package com.example.firedetect.services.Impl;

import com.example.firedetect.entity.Fence;
import com.example.firedetect.mapper.FenceMapper;
import com.example.firedetect.services.FenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FenceServiceImpl implements FenceService {

    @Autowired
    private FenceMapper fenceMapper;

    @Override
    public void createFence(Fence fence) {
        // 创建新的围栏
        fenceMapper.insert(fence);
    }

    @Override
    public List<Fence> getAllFences() {
        // 获取所有围栏
        return fenceMapper.findAll();
    }

    @Override
    public Fence getFenceById(int id) {
        // 根据 ID 获取围栏
        return fenceMapper.findById(id);
    }

    @Override
    public void updateFence(Fence fence) {
        // 更新围栏
        fenceMapper.update(fence);
    }

    @Override
    public void deleteFence(int id) {
        // 删除围栏
        fenceMapper.delete(id);
    }
}

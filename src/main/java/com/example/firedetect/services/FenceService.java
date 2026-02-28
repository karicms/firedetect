package com.example.firedetect.services;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.firedetect.entity.Fence;
import org.springframework.stereotype.Service;

import java.util.List;

@Service//标记为服务类,作用是将该类标记为Spring Bean
public interface FenceService{
    void createFence(Fence fence);
    List<Fence> getAllFences();
    Fence getFenceById(int id);
    void updateFence(Fence fence);
    void deleteFence(int id);

}

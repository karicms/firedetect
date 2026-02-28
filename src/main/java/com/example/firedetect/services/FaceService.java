package com.example.firedetect.services;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.firedetect.entity.Face;
import org.springframework.stereotype.Service;

@Service
public interface FaceService extends IService<Face> {
    void saveFace(Face face);
}

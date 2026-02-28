package com.example.firedetect.services.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.firedetect.entity.Face;
import com.example.firedetect.mapper.FaceMapper;
import com.example.firedetect.services.FaceService;
import org.springframework.stereotype.Service;

@Service
public class FaceServiceImpl extends ServiceImpl<FaceMapper, Face> implements FaceService {

    @Override
    public void saveFace(Face face) {
        this.save(face);//保存人脸信息
    }
}

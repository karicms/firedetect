package com.example.firedetect.services;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.firedetect.entity.PTZtable;
import java.util.List;

public interface PTZService extends IService<PTZtable> {
    // 继承 IService 获得所有基础方法（save/update/delete/get等）

    // 自定义方法声明（按需添加）
    PTZtable getByIp(String ip);
    List<PTZtable> searchByName(String keyword);
}
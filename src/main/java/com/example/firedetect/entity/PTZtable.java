package com.example.firedetect.entity;


import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ptz")
public class PTZtable {

    private Integer id;              // 云台 ID
    private String ipAddress;        // 云台 IP 地址
    private String name;             // 云台名称
    private LocalDateTime createdAt; // 创建时间
    private LocalDateTime updatedAt; // 更新时间

}

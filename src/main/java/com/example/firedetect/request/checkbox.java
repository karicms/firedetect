package com.example.firedetect.request;

import lombok.Data;

@Data
public class checkbox {
    Long id; // 摄像头 ID
    String RGBIP; // RGB 摄像头 IP 地址
    String IFRAIP; // 红外摄像头 IP 地址
    String SensorIP; // 传感器 IP 地址

}

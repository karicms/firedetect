package com.example.firedetect.entity;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TemperaturePoint {
    private double value; // 温度值
    private int x; // x 坐标
    private int y; // y 坐标
}

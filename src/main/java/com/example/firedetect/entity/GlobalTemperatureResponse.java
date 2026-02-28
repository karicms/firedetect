package com.example.firedetect.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GlobalTemperatureResponse {
    private GlobalTemperatureData data;
    private int code;
    private String msg;

    @Data
    @NoArgsConstructor // 使用 Lombok 注解简化代码
    @AllArgsConstructor
    public static class GlobalTemperatureData {
        private TemperaturePoint max;    // 最高温度 [1]
        private TemperaturePoint min;    // 最低温度 [1]
        private TemperatureValue center; // 中心点温度 [1]
        private TemperatureValue avg;    // 平均温度 [1]
    }
}

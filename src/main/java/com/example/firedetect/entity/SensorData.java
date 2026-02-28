package com.example.firedetect.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SensorData {
    private byte type;
    private int[] values;
    private boolean valid;
}
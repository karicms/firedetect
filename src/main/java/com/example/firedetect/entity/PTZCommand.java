package com.example.firedetect.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

// PTZCommand.java
@Data
@AllArgsConstructor
public class PTZCommand {
    private String direction;
    private boolean valid;

    public byte getDirectionCode(String dir) {
        switch (dir) {
            case "UP":
                return 0x08;
            case "DOWN":
                return 0x010;
            case "LEFT":
                return 0x04;
            case "RIGHT":
                return 0x02;
            default:
                return 0x00; // 无效方向
        }
    }
}




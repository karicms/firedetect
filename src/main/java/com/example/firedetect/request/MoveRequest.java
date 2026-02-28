package com.example.firedetect.request;

// MoveRequest.java —— 接收前端请求的 DTO

import lombok.Data;

@Data
public class MoveRequest {
    private String host;
    private String direction;  // "up"/"down"/"left"/"right"
    // getters & setters
}


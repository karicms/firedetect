package com.example.firedetect.entity;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenResponse {
    private TokenData data;
    private int code;
    private String msg;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TokenData {
        private String accessToken;
        private long expireTime; // 过期时间，单位：秒
    }

}

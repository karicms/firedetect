package com.example.firedetect.entity;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor // 使用 Lombok 注解简化代码
@AllArgsConstructor // 使用 Lombok 注解简化代码
public class TokenRequest {

    private String user;
    private String key; // 令牌密钥

}

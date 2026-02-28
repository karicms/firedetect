package com.example.firedetect.entity;

import lombok.Data;

@Data // 使用 Lombok 自动生成 Getter 和 Setter 方法
public class User {
    private Long id;
    private String username;
    private String phoneNumber;
    private String password;
    private String ismanager;

    // Getter 和 Setter 方法

}

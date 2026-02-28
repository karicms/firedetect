package com.example.firedetect.entity;


import lombok.Data;

@Data
public class PTZCommand1 {

    private String direction;
    private String speed;
    private String ip;
    private Integer port;
    private String user;
    private String password;
    private Integer time;

}

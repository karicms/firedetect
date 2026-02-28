package com.example.firedetect.configer;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Data
public class DeviceConfig {

   // @Value("${device.username}")
    private String username;

    //@Value("${device.password}")
    private String password;
}

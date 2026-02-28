package com.example.firedetect.request;

import com.example.firedetect.validation.AtLeastOneNotEmpty;
import lombok.Data;

import javax.validation.constraints.Pattern;

@AtLeastOneNotEmpty(fields = {"rgbIpAddress", "ifraIpAddress", "sensorIpAddress"},
        message = "至少需要提供一个更新字段（IP地址或类型）")
@Data
public class CameraUpdateRequest {

    @Pattern(regexp = "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$|^$",
            message = "IP地址格式无效（示例：192.168.1.1）")  // 正则表达式

    private String rgbIpAddress;

    private String ifraIpAddress;

    private String sensorIpAddress;

}

package com.example.firedetect.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("camera") // 确保与数据库表名一致
public class Camera {
    @TableId(type = IdType.AUTO)
    private Long id;

    // 明确映射数据库列
    @TableField("rgb_ip")
    private String rgbIp;

    @TableField("ifra_ip")
    private String ifraIp;

    @TableField("sensor_ip")
    private String sensorIp;

    private Date createdAt;
    private Date updatedAt;
}
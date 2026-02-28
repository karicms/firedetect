package com.example.firedetect.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.annotation.sql.DataSourceDefinition;
import java.time.LocalDateTime;

@Data
@TableName("faces")
public class Face {
    private Long id;
    private String imageUrl;
}

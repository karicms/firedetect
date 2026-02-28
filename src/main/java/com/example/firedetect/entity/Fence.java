package com.example.firedetect.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.firedetect.handler.ListPointTypeHandler;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
@TableName("fence")
public class Fence {

    @TableId
    private Integer id;                 // 围栏 ID

    @TableField(typeHandler = ListPointTypeHandler.class)
    private String points;     // 围栏的坐标点集合

    private Date createdAt;       // 创建时间

    private Date updatedAt;       // 更新时间

}

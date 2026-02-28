package com.example.firedetect.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.firedetect.entity.Camera;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CameraMapper{

    // 复合查询：根据任意类型IP查询设备
    @Select("SELECT * FROM cameras WHERE rgb_ip = #{ip} OR ifra_ip = #{ip} OR sensor_ip = #{ip}")
    Camera selectByCompositeIp(@Param("ip") String ip); // 复合查询

    // 带设备状态的更新（扩展功能）
    // INSERT 语句修正
    @Insert("INSERT INTO cameras (id,rgb_ip, ifra_ip, sensor_ip, created_at, updated_at) " +
            "VALUES (#{id},#{rgbIp}, #{ifraIp}, #{sensorIp}, NOW(), NOW())")
    int insert(Camera camera);

    // UPDATE 语句修正
    @Update("UPDATE cameras SET " +
            "rgb_ip = #{rgbIp}, " +
            "ifra_ip = #{ifraIp}, " +
            "sensor_ip = #{sensorIp}, " +
            "updated_at = NOW() " +
            "WHERE id = #{id}")
    int updateCameraStatus(Camera camera);

    //删除摄像头
    @Delete("DELETE FROM cameras WHERE id = #{id}")
    boolean deleteById(long id);
    

    // 根据RGB IP查询摄像头
    @Select("SELECT * FROM cameras WHERE rgb_ip = #{ip}")
    Camera selectById(Long id);

    // 查询所有摄像头
    @Select("SELECT * FROM cameras")
    List<Camera> selectList(QueryWrapper<Camera> createdAt);

    // 根据RGB IP查询摄像头
    @Select("SELECT * FROM cameras WHERE rgb_ip = #{ip}")
    Camera selectOne(QueryWrapper<Camera> rgbIp);
}
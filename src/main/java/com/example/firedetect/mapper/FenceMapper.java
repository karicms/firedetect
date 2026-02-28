package com.example.firedetect.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.firedetect.entity.Fence;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FenceMapper extends BaseMapper<Fence> {

    // 插入一个新的围栏，指定 points 字段使用自定义 TypeHandler
    //@Insert("INSERT INTO fence (id,points) VALUES (#{id} #{points, typeHandler=com.example.firedetect.handler.ListPointTypeHandler})")
    @Insert(
            "INSERT INTO fence (id, points) " +
                    "VALUES (#{id}, #{points})"
    )
    int insert(Fence fence);

    // 获取所有围栏，查询时对 points 字段指定 typeHandler 用于反序列化
    @Select("SELECT * FROM fence")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "points", column = "points", typeHandler = com.example.firedetect.handler.ListPointTypeHandler.class)
    })
    List<Fence> findAll();

    // 根据 ID 获取围栏，查询时对 points 字段指定 typeHandler 用于反序列化
    @Select("SELECT * FROM fence WHERE id = #{id}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "points", column = "points", typeHandler = com.example.firedetect.handler.ListPointTypeHandler.class)
    })
    Fence findById(int id);

    // 更新围栏信息，更新时也为 points 字段指定 typeHandler
    @Update("UPDATE fence SET  points = #{points, typeHandler=com.example.firedetect.handler.ListPointTypeHandler} WHERE id = #{id}")
    int update(Fence fence);

    // 删除围栏
    @Delete("DELETE FROM fence WHERE id = #{id}")
    int delete(int id);
}

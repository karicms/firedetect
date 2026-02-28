package com.example.firedetect.mapper;

import com.example.firedetect.entity.User;
import org.apache.ibatis.annotations.*;
@Mapper
public interface UserMapper {


        // 根据用户名查询用户
        @Select("SELECT * FROM users WHERE username = #{username}")
        User findByUsername(String username);

        // 根据手机号查询用户
        @Select("SELECT * FROM users WHERE phone_number = #{phoneNumber}")
        User findByPhoneNumber(String phoneNumber);

        // 插入新用户
        @Insert("INSERT INTO users (username, phone_number, password) VALUES (#{username}, #{phoneNumber}, #{password})")
        @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")  // 自动生成 ID
        int insert(User user);

        // 检查用户名是否已存在
        @Select("SELECT COUNT(*) FROM users WHERE username = #{username}")
        boolean existsByUsername(String username);

        // 检查手机号是否已存在
        @Select("SELECT COUNT(*) FROM users WHERE phone_number = #{phoneNumber}")
        boolean existsByPhoneNumber(String phoneNumber);

        // 更新用户密码
        @Update("UPDATE users SET password = #{password} WHERE username = #{username}")
        int updatePassword(String username, String password);

        // 删除用户
        @Delete("DELETE FROM users WHERE id = #{id}")
        boolean deleteByUserid(long id);

        //获取用户信息
        @Select("SELECT * FROM users WHERE username = #{username}")
        User getUserInfo(String username);
}
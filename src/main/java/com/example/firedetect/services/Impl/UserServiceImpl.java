package com.example.firedetect.services.Impl;

import com.example.firedetect.entity.RegisterRequest;
import com.example.firedetect.entity.User;
import com.example.firedetect.mapper.UserMapper;
import com.example.firedetect.services.UserService;
import com.example.firedetect.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Random;
//TODO: 添加 验证码和用户信息是否匹配的功能
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;  // 引入 UserMapper


    @Override //验证手机号格式
    public boolean isValidPhoneNumber(String phoneNumber) {
        // 正则表达式验证手机号格式
        String regex = "^1[3-9]\\d{9}$";
        return phoneNumber.matches(regex);
    }

    @Override //验证用户名格式
    public boolean isValidUsername(String username) {
        // 进行用户名格式的简单验证
        return username.length() >= 3 && username.length() <= 20;
    }

    @Override //验证用户名是否已存在
    public boolean isUsernameTaken(String username) {
        return userMapper.existsByUsername(username);  // 使用 UserMapper 检查用户名是否已存在
    }

    @Override //验证手机号是否已存在
    public boolean isPhoneNumberTaken(String phoneNumber) {
        return userMapper.existsByPhoneNumber(phoneNumber);  // 使用 UserMapper 检查手机号是否已存在
    }

    @Override //注册用户
    public void registerUser(RegisterRequest registerRequest) {
        // 如果验证通过，保存用户信息到数据库
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPhoneNumber(registerRequest.getPhoneNumber());
        user.setPassword(encodePassword(registerRequest.getPassword()));  // 密码加密
        userMapper.insert(user);  // 使用 UserMapper 插入新用户
    }


    @Override //删除用户
    public boolean delteUser(long id) {
        return userMapper.deleteByUserid(id);  // 使用 UserMapper 删除用户
    }
    //获取用户信息
    public User getUserInfo(String username) {
        return userMapper.getUserInfo(username);  // 使用 UserMapper 获取用户信息
    }

    @Override
    public boolean validateLogin(String username, String password) {
        User user = userMapper.findByUsername(username);  // 根据用户名查找用户
        return user != null && matchPassword(password, user.getPassword());  // 验证密码是否匹配
    }

    @Override
    public String generateToken(String username) {
        // 使用 JWT 生成用户的身份验证 Token
        return JwtUtil.generateToken(username);  // 假设你有一个 `JwtUtil` 类来生成 JWT
    }

    @Override
    public boolean isStrongPassword(String password) {
        // 检查密码的强度，密码长度大于等于8，并且包含数字、字母
        String regex = "(?=.*[0-9])(?=.*[a-zA-Z]).{8,}";
        return password.matches(regex);
    }

    @Override
    public boolean updatePassword(String username, String oldPassword, String newPassword) {
        User user = userMapper.findByUsername(username);  // 根据用户名查找用户
        if (user != null && matchPassword(oldPassword, user.getPassword())) {  // 校验旧密码
            userMapper.updatePassword(username, encodePassword(newPassword));  // 使用 UserMapper 更新密码
            return true;
        }
        return false;  // 旧密码不匹配
    }

    @Override
    public String generateVerificationCode() {
        // 生成一个6位数的随机验证码
        return String.format("%06d", new Random().nextInt(1000000));
    }

    @Override
    public boolean sendVerificationCode(String username, String verificationCode) {
        User user = userMapper.findByUsername(username);  // 根据用户名获取用户
        if (user != null) {
            // 通过邮件或短信发送验证码（具体实现略）
            // sendVerificationCodeToUser(user.getPhoneNumber(), verificationCode);
            return true;  // 假设发送成功
        }
        return false;  // 用户不存在
    }

    // 密码加密
    private String encodePassword(String password) {
        return new BCryptPasswordEncoder().encode(password);  // 使用 BCrypt 加密密码
    }

    // 密码匹配
    private boolean matchPassword(String rawPassword, String encodedPassword) {
        return new BCryptPasswordEncoder().matches(rawPassword, encodedPassword);  // 校验密码是否匹配
    }
}

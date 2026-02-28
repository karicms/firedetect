package com.example.firedetect.controller;


import com.example.firedetect.entity.LoginResponse;
import com.example.firedetect.entity.RegisterRequest;
import com.example.firedetect.entity.User;
import com.example.firedetect.mapper.UserMapper;
import com.example.firedetect.result.Result;
import com.example.firedetect.services.Impl.UserServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController//将类转换成json格式
@RequestMapping("/firedetect/user")
public class UserController {


    @Autowired //注入 UserServiceImpl 实例
    private UserServiceImpl userService;

    @PostMapping("/signup")
    public Result signup(@RequestBody RegisterRequest registerRequest)
    {
        log.info("signup");
        String username = registerRequest.getUsername();
        String password = registerRequest.getPassword();
        String phoneNumber = registerRequest.getPhoneNumber();
        if (!userService.isValidUsername(username)) {
            return Result.fail("用户名格式错误");
        }
        if(userService.isUsernameTaken(username)){
            return Result.fail("用户名已存在");
        }
        if(!userService.isStrongPassword(password))
        {
            return Result.fail("密码格式错误");
        }

        if (!userService.isValidPhoneNumber(phoneNumber)) {
            return Result.fail("手机号格式错误");
        }
        if(userService.isPhoneNumberTaken(phoneNumber)){
            return Result.fail("手机号已存在");
        }
        userService.registerUser(registerRequest);

        return Result.success("注册成功");
    }

    @PostMapping("/login")
    public Result login(@RequestBody RegisterRequest registerRequest)
    {
        // 从请求体中获取用户名和密码，调用 UserService 的 validateLogin 方法进行验证
        boolean isValid = userService.validateLogin(registerRequest.getUsername(), registerRequest.getPassword());
        if (isValid) {
            // 如果验证成功，调用 generateToken 方法生成 JWT Token
            String token = userService.generateToken(registerRequest.getUsername());
            // 构造登录响应对象并返回 200 OK
            LoginResponse response = new LoginResponse(token);
            return Result.success(response);
        } else {
            // 如果验证失败，则返回 401 Unauthorized，并提供错误提示信息
            return Result.fail(HttpStatus.UNAUTHORIZED +"用户名或密码错误");
        }
    }

    @DeleteMapping("/deleteuser")
    public Result deleteuser(@RequestBody RegisterRequest registerRequest)
    {
        log.info("deleteuser");
        String username = registerRequest.getUsername();
        User user= userService.getUserInfo(username);
        long id=user.getId();
        userService.delteUser(id);
        return Result.success("删除成功");
    }

}

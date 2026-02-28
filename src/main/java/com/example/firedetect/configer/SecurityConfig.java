//package com.example.firedetect.configer;
//
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
//
//@Configuration
//public class SecurityConfig extends WebSecurityConfigurerAdapter {
//
//    @Override
//    protected void configure(HttpSecurity http) throws Exception {
//        http
//                .csrf().disable()  // 根据需要禁用 CSRF 保护
//                .authorizeRequests()
//                .antMatchers("/firedetect/user/login", "/firedetect/user/signup").permitAll()  // 放行注册和忘记密码接口
//                .anyRequest().authenticated()  // 其他请求需要认证
//                .and()
//                .httpBasic();  // 这里使用 Basic 认证作为示例
//    }
//}
package com.example.firedetect.configer;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;

@Configuration
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .cors()
                .and()
                .csrf().disable() // 根据需要禁用 CSRF 保护
                .authorizeRequests()
                .anyRequest().permitAll(); // 所有请求均允许访问，不需要认证
    }
}

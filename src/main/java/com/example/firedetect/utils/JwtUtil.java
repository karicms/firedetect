package com.example.firedetect.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.util.Date;

public class JwtUtil {

    // 密钥，实际项目中可以保存在配置文件中，不要硬编码在代码中
    private static final String SECRET_KEY = "EFikLTyI3ORTNsMOSDk8S6lp7PbCZtGXzEDSspJKozc=";

    // JWT有效期：1小时
    private static final long EXPIRATION_TIME = 60 * 60 * 1000;  // 1小时 = 60分钟 * 60秒 * 1000毫秒

    // 生成JWT
    public static String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username)  // 用户名作为主体
                .setIssuedAt(new Date())  // 签发时间
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))  // 设置过期时间
                .signWith(SignatureAlgorithm.HS512, SECRET_KEY)  // 使用HS512算法加密
                .compact();
    }

    // 从JWT中解析用户名
    public static String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
        return claims.getSubject();  // 获取JWT的主体（即用户名）
    }

    // 检查JWT是否过期
    public static boolean isTokenExpired(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token) // 解析JWT的主体
                .getBody();
        return claims.getExpiration().before(new Date());  // 判断过期时间是否早于当前时间
    }

    // 校验JWT是否有效
    public static boolean validateToken(String token, String username) {
        String tokenUsername = getUsernameFromToken(token);
        return (username.equals(tokenUsername) && !isTokenExpired(token));  // 用户名匹配且未过期
    }
}

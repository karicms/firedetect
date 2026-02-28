package com.example.firedetect.utils;

import java.security.SecureRandom;
import java.util.Base64;

public class GenerateSecretKey {

    public static String generateSecretKey() {
        SecureRandom secureRandom = new SecureRandom();
        byte[] key = new byte[32];  // 256 位
        secureRandom.nextBytes(key);
        return Base64.getEncoder().encodeToString(key);  // 使用 Base64 编码
    }

    public static void main(String[] args) {
        System.out.println("Generated Key: " + generateSecretKey());
    }
}
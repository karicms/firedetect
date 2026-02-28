package com.example.firedetect.services.Impl;

import org.apache.commons.codec.digest.DigestUtils;

public class CryptoUtil {

    /**
     * 对输入字符串进行MD5哈希。
     * 使用 Apache Commons Codec 库的 DigestUtils。
     * 注意：MD5是一种过时的哈希算法，不适用于敏感数据加密。
     * 在生产环境中，应使用更安全的加密方法或通过HTTPS/VPN保护传输。
     * @param input 要哈希的字符串
     * @return MD5哈希值（32位小写十六进制字符串）
     */
    public static String md5(String input) {
        // 使用 DigestUtils.md5Hex() 直接获取MD5的十六进制字符串表示 [2]
        return DigestUtils.md5Hex(input);
    }
}

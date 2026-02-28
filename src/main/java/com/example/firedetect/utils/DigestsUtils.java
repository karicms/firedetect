package com.example.firedetect.utils;

import org.apache.commons.codec.binary.Hex;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author ：dzp
 * @date ：Created in 2022/5/12 14:39
 * @description：
 */
public class DigestsUtils {
    /**
     *
     * respon
     * HA1 = MD5（<username>:<reaml>:<psd>）
     * HA2 = MD5(<method>:<disgestUriPath>)
     * response = MD5(HA1:<nonce>:<nc>:<conce>:<qop>:HA2)
     * 给wsse的使用
     * 加密遵循RFC2671规范 将相关参数加密生成一个MD5字符串,并返回
     * http_da_calc_HA1("onvif_test", "IP Camera(C7233)", "onvif123",
     *                                      "5a5446694d3259774e474d36596a6735596a646b4d6a493d", "00000002", "512bb12866dcbc1f", "auth",
     *                                      "GET", "/onvif-http/snapshot?Profile_1", "MD5");
     * @param username 用户名
     * @param realm 401 返回的是 应该是名称
     * @param password 密码
     * @param nonce 401 返回的
     * @param nc 16进制请求认证计数器, 00000001
     * @param cnonce 客户端随机数
     * @param qop auth
     * @param method 请求
     * @param uri 地址  getSnapshotUil返回的
     * @param algorithm 加密方式 一般情况下是MD5
     * @return 获取response
     */
    public static String http_da_calc_HA1(String username, String realm, String password,
                                          String nonce, String nc, String cnonce, String qop,
                                          String method, String uri, String algorithm) {
        String HA1, HA2;
        if ("MD5-sess".equals(algorithm)) {
            HA1 = HA1_MD5_sess(username, realm, password, nonce, cnonce);
        } else {
            HA1 = HA1_MD5(username, realm, password);
        }
        byte[] md5Byte = md5(HA1.getBytes());
        HA1 = new String(Hex.encodeHex(md5Byte));

        md5Byte = md5(HA2(method, uri).getBytes());
        HA2 = new String(Hex.encodeHex(md5Byte));

        String original = HA1 + ":" + (nonce + ":" + nc + ":" + cnonce + ":" + qop) + ":" + HA2;

        md5Byte = md5(original.getBytes());
        return new String(Hex.encodeHex(md5Byte));

    }

    /**
     * algorithm值为MD5时规则
     */
    private static String HA1_MD5(String username, String realm, String password) {
        return username + ":" + realm + ":" + password;
    }

    /**
     * algorithm值为MD5-sess时规则
     */
    private static String HA1_MD5_sess(String username, String realm, String password, String nonce, String cnonce) {
        //      MD5(username:realm:password):nonce:cnonce

        String s = HA1_MD5(username, realm, password);
        byte[] md5Byte = md5(s.getBytes());
        String smd5 = new String(Hex.encodeHex(md5Byte));

        return smd5 + ":" + nonce + ":" + cnonce;
    }

    private static String HA2(String method, String uri) {
        return method + ":" + uri;
    }

    /**
     * 对输入字符串进行md5散列.
     */
    public static byte[] md5(byte[] input) {
        return digest(input, "MD5", null, 1);
    }

    /**
     * 对字符串进行散列, 支持md5与sha1算法.
     */
    private static byte[] digest(byte[] input, String algorithm, byte[] salt, int iterations) {
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm);

            if (salt != null) {
                digest.update(salt);
            }

            byte[] result = digest.digest(input);

            for (int i = 1; i < iterations; i++) {
                digest.reset();
                result = digest.digest(result);
            }
            return result;
        } catch (GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * 字符串中匹配字符串
     * @param qopPattern
     * @param str
     * @return
     */
    public static  String getStr(Pattern qopPattern,String str){
        Matcher matcher = qopPattern.matcher(str);
        if (matcher.find()) {
            return matcher.group(1);

        } else {
            return null;
        }
    }


    /**
     * 获取nonce
     * @return
     */
    public static String getNonce(int index) {
        String base = "abcdefghijklmnopqrstuvwxyz0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        Random random = new Random();
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < index; i++) {
            int number = random.nextInt(base.length());
            sb.append(base.charAt(number));
        }

        return sb.toString();
    }

}

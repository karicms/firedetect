package com.example.firedetect.services.Impl;

import com.example.firedetect.entity.TokenRequest;
import com.example.firedetect.entity.TokenResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;


@Service
public class DeviceAuthService {

    private static final Logger logger = LoggerFactory.getLogger(DeviceAuthService.class);

    private final RestTemplate restTemplate;

    // 令牌缓存
    private String currentAccessToken;
    private long tokenExpiryTimeMillis; // 令牌过期时间戳 (毫秒)

    // 提前刷新时间，例如提前5分钟刷新
    private static final long REFRESH_BEFORE_EXPIRY_MILLIS = 5 * 60 * 1000;

    public DeviceAuthService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * 获取或刷新访问令牌。
     * 如果当前令牌有效且未接近过期，则返回当前令牌；否则，尝试获取新令牌。
     * @param username 设备用户名
     * @param password 设备密码
     * @param deviceIp 设备IP地址
     * @return 有效的accessToken
     * @throws RuntimeException 如果无法获取或刷新令牌
     */
    public synchronized String getOrRefreshToken(String username, String password, String deviceIp) {
        // 检查当前令牌是否仍然有效且未接近过期
        if (currentAccessToken!= null && System.currentTimeMillis() < tokenExpiryTimeMillis - REFRESH_BEFORE_EXPIRY_MILLIS) {
            logger.info("Using cached access token. Expires in {} seconds.", (tokenExpiryTimeMillis - System.currentTimeMillis()) / 1000);
            return currentAccessToken;
        }

        logger.info("Access token expired or needs refresh. Attempting to acquire new token...");
        return acquireNewToken(username, password, deviceIp);
    }

    /**
     * 实际获取新令牌的逻辑。
     * @param username 设备用户名
     * @param password 设备密码
     * @param deviceIp 设备IP地址
     * @return 新获取的accessToken
     * @throws RuntimeException 如果获取令牌失败
     */
    private String acquireNewToken(String username, String password, String deviceIp) {
        String url = String.format("http://%s/api/v1/token", deviceIp);

        // 对用户名和密码进行MD5哈希 [1]
        String hashedUser = CryptoUtil.md5(username);
        String hashedPassword = CryptoUtil.md5(password);

        TokenRequest requestBody = new TokenRequest(hashedUser, hashedPassword);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON); // 设置请求体为JSON格式
        HttpEntity<TokenRequest> requestEntity = new HttpEntity<TokenRequest>(requestBody, headers); // 创建请求实体，包含请求体和头信息

        try {
            TokenResponse tokenResponse = restTemplate.postForObject(url, requestEntity, TokenResponse.class);

            if (tokenResponse!= null && tokenResponse.getCode() == 200 && tokenResponse.getData()!= null) {
                this.currentAccessToken = tokenResponse.getData().getAccessToken();
                // expireTime是秒，转换为毫秒并加上当前时间
                this.tokenExpiryTimeMillis = System.currentTimeMillis() + tokenResponse.getData().getExpireTime() * 1000;
                logger.info("Successfully acquired new access token. Expires at: {}", new java.util.Date(tokenExpiryTimeMillis));
                return this.currentAccessToken;
            } else {
                String errorMessage = tokenResponse!= null? tokenResponse.getMsg() : "Unknown error";
                logger.error("Failed to get access token from device {}. API Code: {}, Message: {}", deviceIp, tokenResponse!= null? tokenResponse.getCode() : "N/A", errorMessage);
                throw new RuntimeException("Failed to get access token: " + errorMessage);
            }
        } catch (HttpClientErrorException e) {
            logger.error("HTTP client error during token acquisition for {}: {} - {}", deviceIp, e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("HTTP error during token acquisition: " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            logger.error("Error during token acquisition for {}: {}", deviceIp, e.getMessage(), e);
            throw new RuntimeException("Error during token acquisition: " + e.getMessage(), e);
        }
    }
}
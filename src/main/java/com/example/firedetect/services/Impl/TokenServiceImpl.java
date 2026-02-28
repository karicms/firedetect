package com.example.firedetect.services.Impl;

import com.example.firedetect.configer.DeviceConfig;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class TokenServiceImpl {
  private final RestTemplate restTemplate;
  private final DeviceConfig deviceConfig;
  private String accessToken;
  public TokenServiceImpl(RestTemplate restTemplate, DeviceConfig deviceConfig) {
    this.restTemplate = restTemplate;
    this.deviceConfig = deviceConfig;
  }

    public String getAccessToken(String ip) {
        if(accessToken == null || isTokenExpired()) {
            refreshToken(ip);
        }
        return accessToken;
    }

    private void refreshToken(String ip) {

        String url = "http://" + ip + "/api/v1/token";

        Map<String, String> request = new HashMap<>();
        request.put("user", md5(deviceConfig.getUsername()));
        request.put("key", md5(deviceConfig.getPassword()));

        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

        if(response.getStatusCode() == HttpStatus.OK) {
            Map<String, Object> data = (Map) response.getBody().get("data");
            this.accessToken = (String) data.get("accessToken");
        } else {
            throw new RuntimeException("Token获取失败: " + response.getBody());
        }
    }

    private String md5(String input) {
        return DigestUtils.md5Hex(input);
    }

    private boolean isTokenExpired() {
        // 实际应根据expireTime判断，此处简化为假设token有效
        return false;
    }
}

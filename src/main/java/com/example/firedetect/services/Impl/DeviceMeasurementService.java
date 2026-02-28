package com.example.firedetect.services.Impl;


import com.example.firedetect.entity.GlobalTemperatureResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Service
public class DeviceMeasurementService {

    private static final Logger logger= LoggerFactory.getLogger(DeviceMeasurementService.class);

    private final RestTemplate restTemplate;
    private final DeviceAuthService authService;

    private String username = "888888"; // 设备用户名

    private String password = "888888"; // 设备密码

    public DeviceMeasurementService(RestTemplate restTemplate, DeviceAuthService authService) {
        this.restTemplate = restTemplate;
        this.authService = authService; // 依赖注入认证服务
    }

    /**
     * 获取热成像设备的最高温度。
     * 会自动处理accessToken的获取和刷新。
     * @param deviceIp 设备IP地址
     * @return 最高温度值
     * @throws RuntimeException 如果获取温度失败
     */
    public GlobalTemperatureResponse getHighestTemperature(String deviceIp) {
        String accessToken = authService.getOrRefreshToken(username, password, deviceIp);

        String url = String.format("http://%s/api/v1/measurement/globTemp", deviceIp);
        HttpHeaders headers = new HttpHeaders();
        headers.set("accessToken", accessToken); // 在HTTP头部设置accessToken [1]
        HttpEntity<String> entity = new HttpEntity<String>(headers); // 创建HTTP实体，包含头部信息

        try {
            ResponseEntity<GlobalTemperatureResponse> responseEntity = restTemplate.exchange(
                    url, HttpMethod.GET, entity, GlobalTemperatureResponse.class); // 发起GET请求获取全局温度数据
            GlobalTemperatureResponse response = responseEntity.getBody();
            if (response!= null && response.getCode() == 200 && response.getData()!= null && response.getData().getMax()!= null) {
                logger.info("Successfully retrieved global temperature from {}. Max temp: {} Min temp:{} AVG temp:{}", deviceIp, response.getData().getMax().getValue(),response.getData().getMin().getValue(), response.getData().getAvg().getValue());
                return response; // 返回全局温度响应对象
            } else if (response!= null && response.getCode() == 10009) {
                // 令牌过期或无效，尝试重新认证并重试 (此逻辑已部分包含在getOrRefreshToken中，但此处可作为二次保障)
                // 在实际应用中，更推荐在拦截器中处理令牌刷新
                logger.warn("Access token invalid or expired (code 10009). Attempting re-authentication and retry for {}.", deviceIp);
                accessToken = authService.getOrRefreshToken(username, password, deviceIp); // 重新获取令牌
                headers.set("accessToken", accessToken); // 更新头部令牌
                entity = new HttpEntity<String>(headers);

                // 再次尝试请求
                responseEntity = restTemplate.exchange(url, HttpMethod.GET, entity, GlobalTemperatureResponse.class);
                response = responseEntity.getBody();
                if (response!= null && response.getCode() == 200 && response.getData()!= null && response.getData().getMax()!= null) {
                    logger.info("Successfully retrieved global temperature after token refresh for {}. Max temp: {}", deviceIp, response.getData().getMax().getValue());
                    return response; // 返回全局温度响应对象
                }
            }
            String errorMessage = response!= null? response.getMsg() : "No response body";
            logger.error("Failed to get highest temperature or data not available. API Message: {}", errorMessage);
            throw new RuntimeException("Failed to get highest temperature or data not available. API Message: " + errorMessage);
        } catch (HttpClientErrorException e) {
            logger.error("HTTP client error during temperature retrieval for {}: {} - {}", deviceIp, e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("HTTP error during temperature retrieval: " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            logger.error("Error during global temperature retrieval for {}: {}", deviceIp, e.getMessage(), e);
            throw new RuntimeException("Error during global temperature retrieval: " + e.getMessage(), e);
        }
    }


}

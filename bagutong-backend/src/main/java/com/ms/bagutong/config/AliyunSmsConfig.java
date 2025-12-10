package com.ms.bagutong.config;

import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.teaopenapi.models.Config;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 阿里云短信认证服务配置
 *
 * @author RobustH
 */
@Slf4j
@Configuration
@ConfigurationProperties(prefix = "aliyun.sms")
@Data
public class AliyunSmsConfig {

    /**
     * AccessKey ID
     */
    private String accessKeyId;

    /**
     * AccessKey Secret
     */
    private String accessKeySecret;

    /**
     * 短信签名
     */
    private String signName;

    /**
     * 验证码模板ID
     */
    private String templateCode;

    /**
     * 服务端点
     */
    private String endpoint = "dypnsapi.aliyuncs.com";

    /**
     * 创建阿里云短信客户端
     *
     * @return Client
     */
    @Bean
    public Client dypnsClient() {
        try {
            Config config = new Config()
                    .setAccessKeyId(accessKeyId)
                    .setAccessKeySecret(accessKeySecret)
                    .setEndpoint(endpoint);
            return new Client(config);
        } catch (Exception e) {
            log.error("创建阿里云短信客户端失败", e);
            throw new RuntimeException("创建阿里云短信客户端失败", e);
        }
    }
}

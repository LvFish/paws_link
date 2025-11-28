package com.example.remote.config;

import com.aliyun.onsmqtt20200420.Client;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//@Configuration
public class AliyunMqttConfig {

    @Value("${aliyun.mqtt.access-key-id}")
    private String accessKeyId;

    @Value("${aliyun.mqtt.access-key-secret}")
    private String accessKeySecret;

    @Value("${aliyun.mqtt.endpoint}")
    private String endpoint;

//    @Bean
    public Client mqttClient() throws Exception {
        // 工程代码建议使用更安全的无 AK 方式，凭据配置方式请参见：https://help.aliyun.com/document_detail/378657.html。
        com.aliyun.teaopenapi.models.Config config = new com.aliyun.teaopenapi.models.Config();
        config.setAccessKeyId(accessKeyId);
        config.setAccessKeySecret(accessKeySecret);
        // Endpoint 请参考 https://api.aliyun.com/product/OnsMqtt
        config.endpoint = endpoint;
        return new Client(config);
    }
}

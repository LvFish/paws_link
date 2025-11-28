package com.example.remote.service;

import com.aliyun.onsmqtt20200420.Client;
import com.aliyun.onsmqtt20200420.models.RegisterDeviceCredentialRequest;
import com.aliyun.onsmqtt20200420.models.RegisterDeviceCredentialResponse;
import com.aliyun.oss.OSS;
import com.aliyun.tea.TeaException;
import com.aliyun.teautil.models.RuntimeOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

//@Service
public class AliyunMqttService {
//    @Autowired
    private Client mqttClient;

    public String register() {
        RegisterDeviceCredentialRequest registerRequest = new RegisterDeviceCredentialRequest();
        RuntimeOptions runtime = new RuntimeOptions();
        registerRequest.setClientId("test_client_id");
        registerRequest.setInstanceId("post-cn-w7k4if4y904");
        try {
            // 复制代码运行请自行打印 API 的返回值
            RegisterDeviceCredentialResponse resp = mqttClient.registerDeviceCredentialWithOptions(registerRequest, runtime);
            System.out.println(resp);
        } catch (TeaException error) {
            // 此处仅做打印展示，请谨慎对待异常处理，在工程项目中切勿直接忽略异常。
            // 错误 message
            System.out.println(error.getMessage());
            // 诊断地址
            System.out.println(error.getData().get("Recommend"));
        } catch (Exception _error) {
            TeaException error = new TeaException(_error.getMessage(), _error);
            // 此处仅做打印展示，请谨慎对待异常处理，在工程项目中切勿直接忽略异常。
            // 错误 message
            System.out.println(error.getMessage());
            // 诊断地址
            System.out.println(error.getData().get("Recommend"));
        }
        return "success";
    }
}

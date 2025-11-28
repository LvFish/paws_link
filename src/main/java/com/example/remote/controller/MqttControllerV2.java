package com.example.remote.controller;

import com.example.remote.service.AliyunMqttService;
import com.example.remote.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//@RestController
@RequestMapping("/mqtt")
public class MqttControllerV2 {
//    @Autowired
    private AliyunMqttService mqttService;

    /**
     * 注册MQTT设备
     * @return 注册结果
     */
    @RequestMapping("/register")
    public String register() {
        return mqttService.register();
    }
}

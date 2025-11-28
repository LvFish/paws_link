package com.example.remote.controller;

import com.example.remote.mqtt.MqttGateWay;
import com.example.remote.utils.ResponseVO;
import com.example.remote.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;


@Controller
@RequestMapping(value = "/mqtt")
public class MqttGateWayController {

    // 用于精准依赖注入
    @Autowired
    @Qualifier("mqttGateWay")
    private MqttGateWay mqttGateWayService;

    /**
     * 向主题发送消息
     *
     * @return
     */
    @PostMapping(value = "/sendMqtt")
    @ResponseBody
    public ResponseVO<String> SendMqtt(@RequestParam String topic, @RequestParam String data) {
        try {
            mqttGateWayService.sendMessageToMqtt(data, topic);
            return Result.success(data);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("操作失败", 500);
    }
}

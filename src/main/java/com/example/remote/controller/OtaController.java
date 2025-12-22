package com.example.remote.controller;

import com.example.remote.mqtt.MqttGateWay;
import com.example.remote.mqtt.MqttInBoundConfiguration;
import com.example.remote.utils.*;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import com.example.remote.entity.ResponseMqtt;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/ota")
public class OtaController {

    private static final Logger logger = LogUtils.getLogger(OtaController.class);

    @Autowired
    @Qualifier("mqttGateWay")
    private MqttGateWay mqttGateWayService;

    @PostMapping(value="/{mac}/push")
    @ResponseBody
    public ResponseVO OtaPush(@PathVariable(value = "mac") String mac, @RequestBody OtaRequest otaRequest) {
//        System.out.println("start ota");
        // mac切换成全大写
        mac = mac.toUpperCase();
        logger.info("start ota");
        ResponseMqtt responseMqtt = new ResponseMqtt();
        responseMqtt.setCmdType(7);
        responseMqtt.setSn(1);
        Map<String, Object> map = new HashMap();
        map.put("mac", mac);
        map.put("ver", otaRequest.getVer());
        map.put("url", otaRequest.getUrl());
        responseMqtt.setData(map);
        String  topic = "root/topic/device/" + mac+"/distribute";
        String str = null;
        try {
            str = JsonUtil.toJson(responseMqtt);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        mqttGateWayService.sendMessageToMqtt(str, topic);
        return Result.success("发送成功");
    }
}

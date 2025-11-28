package com.example.remote.service;

import com.example.remote.dao.DeviceButtonRepository;
import com.example.remote.dao.DeviceRepository;
import com.example.remote.entity.Device;
import com.example.remote.entity.DeviceButton;
import com.example.remote.mqtt.MqttGateWay;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeviceButtonService {

    // 用于精准依赖注入
    @Autowired
    @Qualifier("mqttGateWay")
    private MqttGateWay mqttGateWayService;

    @Autowired
    private DeviceButtonRepository deviceButtonRepository;

    public DeviceButton save(DeviceButton deviceButton) {
        long timeNow = System.currentTimeMillis();
        deviceButton.setCreateTime(timeNow);
        deviceButton.setUpdateTime(timeNow);
        deviceButton.setIsDelete(0);
        return deviceButtonRepository.save(deviceButton);
    }
    public List<DeviceButton> findDeviceButtonByDeviceId(long deviceId) {
        return deviceButtonRepository.findDeviceButtonByDeviceIdAndIsDelete(deviceId, 0);
    }



    public DeviceButton deleteDeviceButton(long deviceId, long buttonId) {
        DeviceButton deviceButton = deviceButtonRepository.findDeviceButtonByIdAndDeviceId(buttonId, deviceId);
        if (deviceButton == null || deviceButton.getIsDelete() == 1){
            return null;
        }
        deviceButton.setIsDelete(1);
        deviceButtonRepository.save(deviceButton);
        return deviceButton;
    }

    public void clickDeviceButton(long deviceId, long buttonId) throws Exception {
        // json处理工具
        DeviceButton deviceButton = deviceButtonRepository.findDeviceButtonByIdAndDeviceId(buttonId, deviceId);
        if (deviceButton == null || deviceButton.getIsDelete() == 1){
            throw new RuntimeException("设备按钮不存在");
        }
        String extend = deviceButton.getExtend();
        if (extend != null && extend.length() > 0) {
            // 记录buttonId发送次数
            mqttGateWayService.sendMessageToMqtt(extend, "root/topic/device/distribute");
        } else {
            throw new RuntimeException("设备按钮错误");
        }
    }

}


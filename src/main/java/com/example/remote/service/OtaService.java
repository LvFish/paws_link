package com.example.remote.service;

import com.example.remote.dao.OtaInfoRepository;
import com.example.remote.entity.Device;
import com.example.remote.entity.OtaInfo;
import com.example.remote.entity.ResponseMqtt;
import com.example.remote.mqtt.MqttGateWay;
import com.example.remote.utils.JsonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Service
public class OtaService {

    @Autowired
    private DeviceService deviceService;
    
    @Autowired
    private OtaInfoRepository otaInfoRepository;
    
    @Autowired
    @Qualifier("mqttGateWay")
    private MqttGateWay mqttGateWayService;

    public boolean needOta(String openId, String mac) {
        // 从otaInfo中查询未删除的ota信息
        OtaInfo otaInfo = otaInfoRepository.findFirstByIsDeleteOrderByIdAsc(0);
        if (otaInfo == null) {
            return false;
        }
        
        // 获取设备信息
        Device device = deviceService.getDevice(mac, openId);
        if (device == null) {
            return false;
        }

        // 比较设备版本与OTA版本
        String deviceVersion = device.getVersion();
        String otaVersion = otaInfo.getVersion();
        
        // 将xx.xx.xx转换成三个数字
        String[] deviceVersionParts = deviceVersion.split("\\.");
        String[] otaVersionParts = otaVersion.split("\\.");

        if (deviceVersion.length() <= 0) {
            return true;
        }
        if (deviceVersionParts.length != 3 || otaVersionParts.length != 3) {
            return false;
        }

        int deviceMajor = Integer.parseInt(deviceVersionParts[0]);
        int deviceMinor = Integer.parseInt(deviceVersionParts[1]);
        int devicePatch = Integer.parseInt(deviceVersionParts[2]);
        
        int otaMajor = Integer.parseInt(otaVersionParts[0]);
        int otaMinor = Integer.parseInt(otaVersionParts[1]);
        int otaPatch = Integer.parseInt(otaVersionParts[2]);
        
        // 计算版本数值
        int deviceVersionValue = deviceMajor * 10000 + deviceMinor * 100 + devicePatch;
        int otaVersionValue = otaMajor * 10000 + otaMinor * 100 + otaPatch;
        
        // 如果设备版本小于OTA版本，则返回false，否则返回true
        return deviceVersionValue < otaVersionValue;
    }

    public boolean needAutoOta(String mac, String version) {
        // 从otaInfo中查询未删除的ota信息
        OtaInfo otaInfo = otaInfoRepository.findFirstByIsDeleteOrderByIdAsc(0);
        if (otaInfo == null) {
            return false;
        }

        // 获取设备信息
        Device device = deviceService.getDeviceByMac(mac);
        if (device != null) {
            return false;
        }

        // 比较设备版本与OTA版本
        String deviceVersion = version;
        String otaVersion = otaInfo.getVersion();

        // 将xx.xx.xx转换成三个数字
        String[] deviceVersionParts = deviceVersion.split("\\.");
        String[] otaVersionParts = otaVersion.split("\\.");

        if (deviceVersion.length() <= 0) {
            return false;
        }
        if (deviceVersionParts.length != 3 || otaVersionParts.length != 3) {
            return false;
        }

        int deviceMajor = Integer.parseInt(deviceVersionParts[0]);
        int deviceMinor = Integer.parseInt(deviceVersionParts[1]);
        int devicePatch = Integer.parseInt(deviceVersionParts[2]);

        int otaMajor = Integer.parseInt(otaVersionParts[0]);
        int otaMinor = Integer.parseInt(otaVersionParts[1]);
        int otaPatch = Integer.parseInt(otaVersionParts[2]);

        // 计算版本数值
        int deviceVersionValue = deviceMajor * 10000 + deviceMinor * 100 + devicePatch;
        int otaVersionValue = otaMajor * 10000 + otaMinor * 100 + otaPatch;

        if (deviceVersionValue >= otaVersionValue) {
            return false;
        }
        // 如果设备版本小于OTA版本，则返回false，否则返回true
        return true;
    }
    
    public boolean deviceOta(String openId, String mac) {
        // 获取设备信息
        Device device = deviceService.getDevice(mac, openId);
        if (device == null) {
            return false;
        }
        
        // 从otaInfo中查询未删除的ota信息
        OtaInfo otaInfo = otaInfoRepository.findFirstByIsDeleteOrderByIdAsc(0);
        if (otaInfo == null) {
            return false;
        }
        mac = mac.toUpperCase();
        
        // 构建MQTT响应对象
        ResponseMqtt responseMqtt = new ResponseMqtt();
        responseMqtt.setCmdType(7);
        responseMqtt.setSn(1);
        
        Map<String, Object> data = new HashMap<>();
        data.put("mac", mac);
//         otaInfo.getVersion() 转换成int
        String[] deviceVersionParts = otaInfo.getVersion().split("\\.");
        int otaVersionValue = Integer.parseInt(deviceVersionParts[0]) * 10000 + Integer.parseInt(deviceVersionParts[1]) * 100 + Integer.parseInt(deviceVersionParts[2]);
        data.put("ver", otaVersionValue);
        data.put("url", otaInfo.getUrl());
        responseMqtt.setData(data);
        
        // 设置MQTT主题
        String topic = "root/topic/device/" + mac + "/distribute";
        
        try {
            // 将对象转换为JSON字符串
            String jsonStr = JsonUtil.toJson(responseMqtt);
            // 发送MQTT消息
            mqttGateWayService.sendMessageToMqtt(jsonStr, topic);
            return true;
        } catch (IOException e) {
            // 处理异常
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean checkOtaResult(String openId, String mac) {
        // 获取设备信息
        Device device = deviceService.getDevice(mac, openId);
        if (device == null) {
            return false;
        }
        
        // 从otaInfo中查询未删除的ota信息
        OtaInfo otaInfo = otaInfoRepository.findFirstByIsDeleteOrderByIdAsc(0);
        if (otaInfo == null) {
            return false;
        }
        
        // 比较设备版本与OTA版本
        String deviceVersion = device.getVersion();
        String otaVersion = otaInfo.getVersion();
        
        // 将xx.xx.xx转换成三个数字
        String[] deviceVersionParts = deviceVersion.split("\\.");
        String[] otaVersionParts = otaVersion.split("\\.");
        
        if (deviceVersionParts.length != 3 || otaVersionParts.length != 3) {
            return false;
        }
        
        int deviceMajor = Integer.parseInt(deviceVersionParts[0]);
        int deviceMinor = Integer.parseInt(deviceVersionParts[1]);
        int devicePatch = Integer.parseInt(deviceVersionParts[2]);
        
        int otaMajor = Integer.parseInt(otaVersionParts[0]);
        int otaMinor = Integer.parseInt(otaVersionParts[1]);
        int otaPatch = Integer.parseInt(otaVersionParts[2]);
        
        // 计算版本数值
        int deviceVersionValue = deviceMajor * 10000 + deviceMinor * 100 + devicePatch;
        int otaVersionValue = otaMajor * 10000 + otaMinor * 100 + otaPatch;
        
        // 如果设备版本大于等于OTA版本，则OTA成功，返回true，否则返回false
        return deviceVersionValue >= otaVersionValue;
    }
}

package com.example.remote.service;


import com.example.remote.dao.*;
import com.example.remote.entity.*;
import com.example.remote.mqtt.MqttGateWay;
import com.example.remote.utils.JsonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DeviceService {

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private BaseDeviceRepository baseDeviceRepository;

    @Autowired
    private BaseDeviceButtonRepository baseDeviceButtonRepository;

    @Autowired
    private DeviceMappingRepository deviceMappingRepository;

    @Autowired
    private UpdateRecordRepository updateRecordRepository;

    @Autowired
    @Qualifier("mqttGateWay")
    private MqttGateWay mqttGateWayService;

    public Device saveDevice(Device device) {
        long timeNow = System.currentTimeMillis();
        device.setMac(device.getMac().toLowerCase());
        device.setCreateTime(timeNow);
        device.setUpdateTime(timeNow);
        device.setIsDelete(0);
        return deviceRepository.save(device);
    }

    public Device getDevice(String mac, String openId) {
        Device device = deviceRepository.findDeviceByMacAndOpenIdAndIsDelete(mac, openId, 0);
        if (device == null || device.getIsDelete() == 1){
            return null;
        }
        return device;
    }

    public Device getDeviceByMac(String mac) {
        Device device = deviceRepository.findFirstByMacAndIsDeleteOrderByDeviceIdAsc(mac, 0);
        if (device == null || device.getIsDelete() == 1){
            return null;
        }
        return device;
    }

    public List<Device> findDeviceByUserId(String openId) {
        return deviceRepository.findDeviceByOpenIdAndIsDelete(openId, 0);
    }

    public Device findDeviceByDeviceId(long deviceId) {
        return deviceRepository.findDeviceByDeviceId(deviceId);
    }

    public Device deleteDevice(String openId, long deviceId) {
        Device device = deviceRepository.findDeviceByDeviceIdAndOpenId(deviceId, openId);
        if (device == null || device.getIsDelete() == 1){
            return null;
        }
        device.setIsDelete(1);
        deviceRepository.save(device);
        return device;
    }

    public List<BaseDevice> getBaseDeviceList() {
        List<BaseDevice> list = baseDeviceRepository.findDeviceButtonBaseDeviceByIsDelete(0);
        return list;
    }

    public BaseDevice saveBaseDevice(BaseDevice baseDevice) {
        BaseDevice save = baseDeviceRepository.save(baseDevice);
        return save;
    }

    public List<BaseDeviceButton> getBaseDeviceButtonList(long baseDeviceId) {
        List<BaseDeviceButton> list = baseDeviceButtonRepository.findBaseDeviceButtonByBaseDeviceIdAndIsDelete(baseDeviceId, 0);
        return list;
    }

    public Map<Long, List<BaseDeviceButton>> mGetBaseDeviceButtonList(List<Long> baseDeviceIds) {
        List<BaseDeviceButton> buttons = baseDeviceButtonRepository.findBaseDeviceButtonByBaseDeviceIdInAndIsDelete(baseDeviceIds, 0);
        Map<Long, List<BaseDeviceButton>> resultMap =
                buttons.stream()
                        .collect(Collectors.groupingBy(BaseDeviceButton::getBaseDeviceId));
        return resultMap;
    }

    public BaseDeviceButton saveBaseDeviceButton(BaseDeviceButton baseDeviceButton) {
        BaseDeviceButton save = baseDeviceButtonRepository.save(baseDeviceButton);
        return save;
    }

    public List<DeviceMapping> getDeviceMappingList(long deviceId) {
        return deviceMappingRepository.findDeviceMappingByDeviceIdAndIsDelete(deviceId, 0);
    }

    public DeviceMapping saveDeviceMapping(DeviceMapping deviceMapping) {
        return deviceMappingRepository.save(deviceMapping);
    }

    public DeviceMapping deleteDeviceMapping(long deviceId, long mappingId) {
        DeviceMapping deviceMapping = deviceMappingRepository.findDeviceMappingById(mappingId);
        if (deviceMapping == null || deviceMapping.getIsDelete() == 1 || deviceMapping.getDeviceId() != deviceId){
            return null;
        }
        deviceMapping.setIsDelete(1);
        deviceMappingRepository.save(deviceMapping);
        return deviceMapping;
    }

    public DeviceMapping getDeviceMapping(long deviceId, long baseId) {
        return deviceMappingRepository.findDeviceMappingByDeviceIdAndBaseId(deviceId, baseId);
    }

    public void clickDeviceButton(long deviceId, long baseDeviceId, long buttonId, long clickCount) {
//        DeviceMapping deviceMapping = deviceMappingRepository.findDeviceMappingByDeviceIdAndBaseId(deviceId, baseDeviceId);
//        if (deviceMapping == null || deviceMapping.getIsDelete() == 1 || deviceMapping.getDeviceId()!= deviceId){
//            throw new RuntimeException("点击失败");
//        }
        // 发出mqtt
        Device device = deviceRepository.findDeviceByDeviceId(deviceId);
        BaseDeviceButton deviceButton = baseDeviceButtonRepository.findBaseDeviceButtonById(buttonId);
        try {
            ButtonExtend extend = JsonUtil.fromJson(deviceButton.getExtend(), ButtonExtend.class);
            ButtonMqtt mqtt = new ButtonMqtt();
            mqtt.setSn(clickCount%255);
            mqtt.setCmdType(extend.getCmdType());
            ButtonMqttData data = new ButtonMqttData();
            data.setSignalName(extend.getData().getSignalName());
            data.setLoopNumber(extend.getData().getLoopNumber());
            data.setAddRess(extend.getData().getAddRess());
            long codeDataLen = extend.getData().getCodeData().length;
            List<Long> codeData = new ArrayList<>();
            codeData.add(extend.getData().getAddRess());
            codeData.add(extend.getData().getCodeData()[(int) ((clickCount-1)%codeDataLen)]);
            data.setCodeData(codeData);
            mqtt.setData(data);
            String json = JsonUtil.toJson(mqtt);
            mqttGateWayService.sendMessageToMqtt(json, "root/topic/device/"+device.getMac().toUpperCase()+"/distribute");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void updateDeviceStatusAndVersion(
            String mac,
            String version
    ) {
        long timeNow = System.currentTimeMillis();
        long updateRow = deviceRepository.updateUpdateTimeAndVersionByMacAndIsDelete(mac, version, 0, timeNow);
        //        System.out.println("更新行数：" + updateRow);
    }

    public List<Device> findDeviceByUpdateTime(long updateTime) {
        return deviceRepository.findByUpdateTimeAfterAndIsDelete(updateTime, 0);
    }

    public UpdateRecord saveUpdateRecord(UpdateRecord updateRecord) {
        return updateRecordRepository.save(updateRecord);
    }

    public List<UpdateRecord> findUpdateRecordByMac(String mac) {
        // 获取当前时间0点0分的毫秒级时间戳
        long currentTime = System.currentTimeMillis();
        long currentDay = currentTime / (24 * 60 * 60 * 1000) * (24 * 60 * 60 * 1000);
        return updateRecordRepository.findByMacAndCreateTimeAfter(mac, currentDay);
    }
}
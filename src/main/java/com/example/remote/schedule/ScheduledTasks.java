package com.example.remote.schedule;

import com.example.remote.aspect.LogAspect;
import com.example.remote.entity.ButtonMqtt;
import com.example.remote.entity.ButtonMqttData;
import com.example.remote.entity.Device;
import com.example.remote.mqtt.MqttGateWay;
import com.example.remote.service.DeviceService;
import com.example.remote.utils.JsonUtil;
import com.example.remote.utils.LogUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class ScheduledTasks {
    private static final Logger logger = LogUtils.getLogger(ScheduledTasks.class);

    // 格式化日期时间
    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private DeviceService deviceService;

    @Autowired
    @Qualifier("mqttGateWay")
    private MqttGateWay mqttGateWayService;


    /**
     * 固定延迟执行：上一次任务执行完毕后，延迟固定时间再执行
     * 这里表示上一次执行完后，延迟1秒再执行
     */
//    @Scheduled(fixedDelay = 1000)
//    public void scheduleTaskWithFixedDelay() {
//        System.out.println("Fixed Delay Task - 执行时间: " + dateTimeFormatter.format(LocalDateTime.now()));
//    }

    /**
     * 固定速率执行：按照固定的时间间隔执行，不管上一次任务是否完成
     * 这里表示每2秒执行一次
     * 从0点开始，每二十分钟执行一次
     */
    @Scheduled(cron = "0 0/20 * * * ?")
    public void scheduleTaskWithFixedRate() {
        LogUtils.info(logger, "Fixed Rate Task - 执行时间: {}", dateTimeFormatter.format(LocalDateTime.now()));
        scheduleTaskWithCar();
    }

    @Scheduled(cron = "0 19,39,59 * * * ?")
    public void scheduleTaskWithFixedRateV2() {
        LogUtils.info(logger, "Fixed Rate Task - 执行时间: {}", dateTimeFormatter.format(LocalDateTime.now()));
        scheduleTaskWithCar();
    }

    @Scheduled(cron = "0 1,21,41 * * * ?")
    public void scheduleTaskWithFixedRateV3() {
        LogUtils.info(logger, "Fixed Rate Task - 执行时间: {}", dateTimeFormatter.format(LocalDateTime.now()));
        scheduleTaskWithCar();
    }

    // 从0点开始，每三个小时执行一次
//     @Scheduled(cron = "0 0/10 * * * ?")
//     public void scheduleTaskWithFixedRateV2() {
//         System.out.println("Fixed Rate Task - 执行时间: " + dateTimeFormatter.format(LocalDateTime.now()));
// //        scheduleTaskWithDoor();
//     }

    public void scheduleTaskWithDoor() {
        LogUtils.info(logger, "scheduleTaskWithDoor");
        // 获取所有在线的中继器
        // 近20分钟有心跳
        // 获取当前时间前二十分钟的秒级时间戳
        long twentyMinutesAgo = System.currentTimeMillis() - (60 * 20 * 1000);
        // 查询所有更新时间在 twentyMinutesAgo 之前的设备
        List<Device> devices = deviceService.findDeviceByUpdateTime(twentyMinutesAgo);
        // 给所有中继器发送信号 手动模式 和灯光关信号
        // devices 获取mac 并去重
        Set<String> macSet = new HashSet<>();
        for (Device device : devices) {
            macSet.add(device.getMac());
        }
        for (String mac : macSet) {
            LogUtils.info(logger, "device mac: {}", mac);
            // 发送信号
            try {
                sendCloseDoor(mac);
                Thread.sleep(600);
                sendCloseDoor(mac);
            } catch (IOException e) {
                throw new RuntimeException(e);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void scheduleTaskWithCar() {
        LogUtils.info(logger, "scheduleTaskWithCar");
        // 获取所有在线的中继器
        // 近20分钟有心跳
        // 获取当前时间前二十分钟的秒级时间戳
        long twentyMinutesAgo = System.currentTimeMillis() - (60 * 20 * 1000);
        // 查询所有更新时间在 twentyMinutesAgo 之前的设备
        List<Device> devices = deviceService.findDeviceByUpdateTime(twentyMinutesAgo);
        // 给所有中继器发送信号 手动模式 和灯光关信号
        // devices 获取mac 并去重
        Set<String> macSet = new HashSet<>();
        for (Device device : devices) {
            macSet.add(device.getMac());
        }
        for (String mac : macSet) {
            LogUtils.info(logger, "device mac: {}", mac);
            // 异步发送信号
            new Thread(() -> {
                try {
                    sendManual(mac);
                    // 休眠1s
                    Thread.sleep(1000);
                    sendCloseLight(mac);
                } catch (IOException | InterruptedException e) {
                    String msg = String.format("异步发送消息失败, mac: %s", mac);
                    LogUtils.error(logger, msg, e);
                }
            }).start();
        }
    }

    public void sendManual(String mac) throws IOException {
        //手动模式
        ButtonMqtt mqtt = new ButtonMqtt();
        mqtt.setCmdType(1);
        mqtt.setSn(1);
        ButtonMqttData data = new ButtonMqttData();
        data.setSignalName("433MHz-1A");
        data.setLoopNumber(8);
        data.setAddRess(179);
        List<Long> codeData = new ArrayList<>();
        codeData.add((long) 179);
        codeData.add((long) 87);
        data.setCodeData(codeData);
        mqtt.setData(data);
        String json = JsonUtil.toJson(mqtt);
        LogUtils.info(logger, "device mac: {} send json: {}", mac, json);
        mqttGateWayService.sendMessageToMqtt(json, "root/topic/device/"+mac.toUpperCase()+"/distribute");
    }

    public void sendCloseLight(String mac) throws IOException {
        //灯光关闭
        ButtonMqtt mqtt = new ButtonMqtt();
        mqtt.setCmdType(1);
        mqtt.setSn(1);
        ButtonMqttData data = new ButtonMqttData();
        data.setSignalName("433MHz-1A");
        data.setLoopNumber(8);
        data.setAddRess(179);
        List<Long> codeData = new ArrayList<>();
        codeData.add((long) 179);
        codeData.add((long) 83);
        data.setCodeData(codeData);
        mqtt.setData(data);
        String json = JsonUtil.toJson(mqtt);
        LogUtils.info(logger, "device mac: {} send json: {}", mac, json);
        mqttGateWayService.sendMessageToMqtt(json, "root/topic/device/"+mac.toUpperCase()+"/distribute");
    }

    //关闭门夹
    public void sendCloseDoor(String mac) throws IOException {
        //灯光关闭
        ButtonMqtt mqtt = new ButtonMqtt();
        mqtt.setCmdType(1);
        mqtt.setSn(1);
        ButtonMqttData data = new ButtonMqttData();
        data.setSignalName("433MHz-2A");
        data.setLoopNumber(8);
        data.setAddRess(255);
        List<Long> codeData = new ArrayList<>();
        codeData.add((long) 255);
        codeData.add((long) 104);
        data.setCodeData(codeData);
        mqtt.setData(data);
        String json = JsonUtil.toJson(mqtt);
        LogUtils.info(logger, "device mac: {} send json: {}", mac, json);
        mqttGateWayService.sendMessageToMqtt(json, "root/topic/device/"+mac.toUpperCase()+"/distribute");
    }
}

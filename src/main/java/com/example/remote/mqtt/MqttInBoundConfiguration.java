package com.example.remote.mqtt;

import com.example.remote.aspect.LogAspect;
import com.example.remote.dto.MqttRequestDTO;
import com.example.remote.entity.ButtonExtend;
import com.example.remote.entity.ButtonMqtt;
import com.example.remote.entity.ButtonMqttData;
import com.example.remote.entity.ResponseMqtt;
import com.example.remote.service.DeviceService;
import com.example.remote.utils.JsonUtil;
import com.example.remote.utils.LogUtils;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.IntegrationComponentScan;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.core.MessageProducer;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.support.DefaultPahoMessageConverter;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.messaging.*;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

/**
 * 实现了对 inboundtopic 中的主题监听，当有消息推送到 inboundtopic 主题上时可以接受
 * MQTT 消费端
 */

@Configuration
@IntegrationComponentScan
public class MqttInBoundConfiguration {

    private static final Logger logger = LogUtils.getLogger(MqttInBoundConfiguration.class);

    @Autowired
    @Qualifier("mqttGateWay")
    private MqttGateWay mqttGateWayService;

    @Autowired
    private DeviceService deviceService;

    @Bean
    public MessageChannel mqttInputChannel() {
        return new DirectChannel();
    }

    /**
     * 自动注入
     */
    @Autowired
    private MqttConfiguration mqttProperties;

    /**
     * 创建MQTT客户端连接
     */
    @Bean
    public MqttPahoClientFactory mqttInClient() {
        DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();
        // 如果配置中有多个连接地址，就可以使用split来分割进行存储
        String[] mqttServerUrls = mqttProperties.getUrl().split(",");
        MqttConnectOptions options = new MqttConnectOptions();
        options.setServerURIs(mqttServerUrls);
        options.setAutomaticReconnect(true);
        options.setMaxReconnectDelay(10000);
        options.setCleanSession(true);  // 断开后是否清除会话
//        options.setKeepAliveInterval(mqttProperties.getKeepalive());  // 心跳间隔

        options.setUserName(mqttProperties.getUsername());
        options.setPassword(mqttProperties.getPassword().toCharArray());
        options.setKeepAliveInterval(60);

        //接受离线消息
        options.setCleanSession(true);
        factory.setConnectionOptions(options);
        return factory;
    }

    /**
     * 配置Client，监听Topic
     * 监听MQTT主题并将消息发送到指定通道
     * 如果要配置多个client，应该怎么处理呢？这个也简单, 模仿此方法，多写几个client
     */
    @Bean
    public MessageProducer inBound() {
        // 如果配置中有多个主题订阅，就可以使用split来分割进行存储
        String[] inBoundTopics = mqttProperties.getTopics().split(",");
        // 用于监听mqtt主题客户端，并接收到的消息传为Spring Integration消息，然后发送到指定的消息通道中，
        // 使用mqttInClient方法创建MQTT客户端，并指定要订阅的主题
        MqttPahoMessageDrivenChannelAdapter adapter = new MqttPahoMessageDrivenChannelAdapter(
                mqttProperties.getClientId() + "_inbound",
                mqttInClient(),
                inBoundTopics);
        // 适配器还设置了完成超时、QoS等级、消息转换器以及输出通道
        adapter.setCompletionTimeout(1000 * 5);
        adapter.setQos(0);
        adapter.setConverter(new DefaultPahoMessageConverter());
        // 当MQTT客户端接收到来自指定主题的消息时，适配器会将消息发送到mqttInputChannel()指定的通道中
        adapter.setOutputChannel(mqttInputChannel());
        return adapter;
    }

    /**
     * 通过通道获取数据，即处理MQTT发过来的消息，可以通过 MQTTX 工具发送数据测试
     */
    @Bean
    @ServiceActivator(inputChannel = "mqttInputChannel") // 异步处理
    public MessageHandler handler() {
        return new MessageHandler() {
            // 处理消息
            @Override
            public void handleMessage(Message<?> message) throws MessagingException {
                // 获取负载
                Object payload = message.getPayload();
                // 获取消息头
                MessageHeaders messageHeaders = message.getHeaders();
                // 获取消息id
                UUID packetId = messageHeaders.getId();
                // 获取qos等级
                Object qos = messageHeaders.get(MqttHeaders.RECEIVED_QOS);
                // 获取接收的主题
                Object topic = messageHeaders.get(MqttHeaders.RECEIVED_TOPIC);
                if (!topic.toString().equals("root/topic/device/report")) {
                    String handMessage = "MQTT Client " + " packetId：" + packetId
                            + "\nReceive payLoad：" + payload
                            + "\tQOS：" + qos
                            + "\nTopics：" + topic;
                    LogUtils.info(logger, "返回的数据打印：{}", handMessage);
                } else {
                    //处理mqtt消息
                    try {
                        String str = payload.toString();
                        MqttRequestDTO data = JsonUtil.fromJson(str, MqttRequestDTO.class);
                        switch ((int) data.getCmdType()) {
                            case 3:
                                LogUtils.info(logger, "心跳打印日志：{}", payload);
                                // todo ljw
                                Map<String, Object> objectMap = data.getData();
                                String mac = (String) objectMap.get("mac");
                                String version = (String) objectMap.get("ver");
                                if (mac.length() > 0) {
                                    deviceService.updateDeviceStatusAndVersion(mac.toLowerCase(), version);
                                    String sendTopic = "root/topic/device/"+mac+"/distribute";
                                    SendResponseMqtt(sendTopic, 4, (int)data.getSn(), 0);
                                }
                                break;
                            case 2:
                                // 按钮点击的上报记录
                                objectMap = data.getData();
                                mac = (String) objectMap.get("mac");

                                LogUtils.info(logger, "按钮点击上报信息：{}", payload);
                                break;
                            default:
                                LogUtils.info(logger, "返回的数据打印：{}", payload);
                        }
                    } catch (IOException e) {
                        System.out.println("请求错误：" + e.toString());
                    } catch (Exception e) {
                        System.out.println("请求错误：" + e.toString());
                    }
                }
            }
        };
    }

    public void SendResponseMqtt(String topic, int cmdType, int cn, int resultCode) throws Exception {
        ResponseMqtt mqtt = new ResponseMqtt();
        mqtt.setCmdType(cmdType);
        mqtt.setSn(cn);
        mqtt.setData(Map.of("resultCode", resultCode));
        String json = JsonUtil.toJson(mqtt);
        mqttGateWayService.sendMessageToMqtt(json, topic);
    }

}
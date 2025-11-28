package com.example.remote.mqtt;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;

/**
 * MQTT 生产端
 *
 */

@Configuration
public class MqttOutBoundConfiguration {

    @Autowired
    MqttConfiguration mqttConfiguration;

    /**
     * 指定某一个主题发送信息
     * @return
     */
    @Bean
    public MessageChannel mqttOutBoundChannelIOT(){
        return new DirectChannel();
    }

    /**
     * 创建MQTT客户端连接，配置连接的参数选项
     */
    @Bean
    public MqttPahoClientFactory mqttOutClient(){
        DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();
        // 如果配置中有多个连接地址，就可以使用split来分割进行存储
        String[] mqttServerUrls = mqttConfiguration.getUrl().split(",");
        MqttConnectOptions options = new MqttConnectOptions();
        options.setServerURIs(mqttServerUrls);
        options.setUserName(mqttConfiguration.getUsername());
        options.setPassword(mqttConfiguration.getPassword().toCharArray());
        //接受离线消息，告诉代理客户端是否要建立持久会话 false为建立持久
        options.setCleanSession(false);
        factory.setConnectionOptions(options);
        return factory;
    }

    /**
     * 指定某一个通过发送mqtt信息
     * @return
     */
    @Bean
    @ServiceActivator(inputChannel = "mqttOutBoundChannelIOT")
    public MessageHandler mqttOutBoundIOT(){
        MqttPahoMessageHandler messageHandler = new MqttPahoMessageHandler(mqttConfiguration.getClientId()+"_outbound",
                mqttOutClient());
        // 如果没有传入主题就会给默认主题发送信息
        messageHandler.setDefaultTopic("iots");
        messageHandler.setAsync(true);
        return messageHandler;
    }
}
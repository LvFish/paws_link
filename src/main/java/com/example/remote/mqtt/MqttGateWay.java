package com.example.remote.mqtt;

import org.springframework.integration.annotation.MessagingGateway;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.messaging.handler.annotation.Header;

/**
 * mqtt 网关服务
 */

@MessagingGateway(defaultRequestChannel = "mqttOutBoundChannelIOT")
public interface MqttGateWay {

    /**
     * 给指定主题发信息
     * @param data
     */
    void sendMessageToMqtt(String data);

    /**
     * 通过主题名称发信息
     * @param data
     * @param topic
     */
    void sendMessageToMqtt(String data, @Header(MqttHeaders.TOPIC)String topic);

    /**
     * 通过主题名称发文件
     * @param fileContent
     * @param topic
     */
    void sendFileToMqtt(byte[] fileContent, @Header(MqttHeaders.TOPIC)String topic);

    /**
     * 通过主题名称和qos类型发送消息
     * @param data
     * @param topic
     * @param qos
     */
    void sendMessageToMqTT(String data, @Header(MqttHeaders.TOPIC)String topic, @Header(MqttHeaders.QOS)int qos);
}
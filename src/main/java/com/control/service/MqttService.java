package com.control.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MqttService {

    @Value("${mqtt.topic}")
    private String topic;

    private final MqttClient mqttClient;

    @PostConstruct
    public void subscribe() throws MqttException {
        mqttClient.subscribe(topic, (topic, message) -> {
            String payload = new String(message.getPayload());
            System.out.println("Received [" + topic + "]: " + payload);
        });
    }

    public void publish(String topic, String message) throws MqttException {
        MqttMessage mqttMessage = new MqttMessage(message.getBytes());
        mqttMessage.setQos(1);
        mqttClient.publish(topic, mqttMessage);
    }
}

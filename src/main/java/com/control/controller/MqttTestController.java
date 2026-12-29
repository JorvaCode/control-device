package com.control.controller;

import com.control.service.MqttService;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mqtt")
public class MqttTestController {

    private final MqttService mqttService;

    public MqttTestController(MqttService mqttService) {
        this.mqttService = mqttService;
    }

    @PostMapping("/publish")
    public ResponseEntity<String> sendMessage(@RequestParam String topic, @RequestParam String message) {
        try {
            mqttService.publish(topic, message);
            return ResponseEntity.ok("MQTT Message Sent");
        } catch (MqttException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("MQTT broker unavailable, retry later");
        }
    }
}

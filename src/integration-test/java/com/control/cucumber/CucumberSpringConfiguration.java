package com.control.cucumber;

import io.cucumber.spring.CucumberContextConfiguration;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CucumberSpringConfiguration {

    @MockitoBean
    private MqttClient mqttClient;

    @MockitoBean
    private TaskScheduler taskScheduler;
}

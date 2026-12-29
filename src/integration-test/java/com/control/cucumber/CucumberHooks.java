package com.control.cucumber;

import com.control.cucumber.context.ScenarioContext;
import com.control.repository.UserRepository;
import io.cucumber.java.Before;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.springframework.beans.factory.annotation.Autowired;

import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

public class CucumberHooks {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MqttClient mqttClient;

    @Autowired
    private ScenarioContext scenarioContext;

    @Before
    public void resetScenarioState() {
        userRepository.deleteAll();
        reset(mqttClient);
        when(mqttClient.isConnected()).thenReturn(true);
        scenarioContext.reset();
    }
}

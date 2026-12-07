package com.control;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class DeviceApplicationTests {

	@MockitoBean
	private MqttClient mqttClient;

	@Test
	void contextLoads() {
	}
}

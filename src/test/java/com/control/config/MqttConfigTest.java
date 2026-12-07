package com.control.config;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.verify;

class MqttConfigTest {

    private static final String BROKER_URL = "tcp://localhost:1883";

    private MqttConfig mqttConfig;

    @BeforeEach
    void setUp() {
        mqttConfig = new MqttConfig();
        ReflectionTestUtils.setField(mqttConfig, "brokerUrl", BROKER_URL);
    }

    @Test
    void mqttClientCreatesAndConnectsClientWithExpectedOptions() throws Exception {
        List<Object[]> constructorCalls = new ArrayList<>();
        try (MockedConstruction<MqttClient> construction = mockConstruction(MqttClient.class, (mock, context) -> constructorCalls.add(context.arguments().toArray()))) {

            MqttClient client = mqttConfig.mqttClient();

            assertThat(construction.constructed()).containsExactly(client);
            assertThat(constructorCalls).hasSize(1);

            Object[] constructorArguments = constructorCalls.getFirst();
            assertThat(constructorArguments[0]).isEqualTo(BROKER_URL);
            assertThat(constructorArguments[1].toString()).startsWith("SpringBootClient_");
            assertThat(constructorArguments[2]).isInstanceOf(MemoryPersistence.class);

            org.mockito.ArgumentCaptor<MqttConnectOptions> optionsCaptor =  org.mockito.ArgumentCaptor.forClass(MqttConnectOptions.class);
            verify(client).connect(optionsCaptor.capture());

            MqttConnectOptions options = optionsCaptor.getValue();
            assertThat(options.isCleanSession()).isTrue();
            assertThat(options.isAutomaticReconnect()).isTrue();
        }
    }

    @Test
    void mqttConfigIsConfigurationWithMqttClientBean() throws Exception {
        assertThat(MqttConfig.class.isAnnotationPresent(org.springframework.context.annotation.Configuration.class)).isTrue();

        Method method = MqttConfig.class.getMethod("mqttClient");
        assertThat(method.isAnnotationPresent(org.springframework.context.annotation.Bean.class)).isTrue();
    }
}

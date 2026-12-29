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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class MqttConfigTest {

    private static final String BROKER_URL = "tcp://localhost:1883";

    private MqttConfig mqttConfig;

    @BeforeEach
    void setUp() {
        mqttConfig = new MqttConfig();
        ReflectionTestUtils.setField(mqttConfig, "brokerUrl", BROKER_URL);
        ReflectionTestUtils.setField(mqttConfig, "username", "");
        ReflectionTestUtils.setField(mqttConfig, "password", "");
    }

    @Test
    void mqttClientCreatesClientWithExpectedConstructorArgumentsWithoutConnecting() throws Exception {
        List<Object[]> constructorCalls = new ArrayList<>();
        try (MockedConstruction<MqttClient> construction = mockConstruction(MqttClient.class, (mock, context) -> constructorCalls.add(context.arguments().toArray()))) {

            MqttClient client = mqttConfig.mqttClient();

            assertThat(construction.constructed()).containsExactly(client);
            assertThat(constructorCalls).hasSize(1);

            Object[] constructorArguments = constructorCalls.getFirst();
            assertThat(constructorArguments[0]).isEqualTo(BROKER_URL);
            assertThat(constructorArguments[1].toString()).startsWith("SpringBootClient_");
            assertThat(constructorArguments[2]).isInstanceOf(MemoryPersistence.class);

            verify(client, never()).connect(any(MqttConnectOptions.class));
        }
    }

    @Test
    void mqttConnectOptionsWithoutCredentialsShouldUseSafeDefaults() {
        MqttConnectOptions options = mqttConfig.mqttConnectOptions();

        assertThat(options.isCleanSession()).isTrue();
        assertThat(options.isAutomaticReconnect()).isFalse();
        assertThat(options.getConnectionTimeout()).isEqualTo(10);
        assertThat(options.getKeepAliveInterval()).isEqualTo(30);
        assertThat(options.getUserName()).isNull();
        assertThat(options.getPassword()).isNull();
    }

    @Test
    void mqttConnectOptionsWithCredentialsShouldSetUsernameAndPassword() {
        ReflectionTestUtils.setField(mqttConfig, "username", "mqtt-user");
        ReflectionTestUtils.setField(mqttConfig, "password", "mqtt-pass");

        MqttConnectOptions options = mqttConfig.mqttConnectOptions();

        assertThat(options.getUserName()).isEqualTo("mqtt-user");
        assertThat(options.getPassword()).isEqualTo("mqtt-pass".toCharArray());
    }

    @Test
    void mqttConfigIsConfigurationWithExpectedBeans() throws Exception {
        assertThat(MqttConfig.class.isAnnotationPresent(org.springframework.context.annotation.Configuration.class)).isTrue();

        Method clientMethod = MqttConfig.class.getMethod("mqttClient");
        assertThat(clientMethod.isAnnotationPresent(org.springframework.context.annotation.Bean.class)).isTrue();

        Method optionsMethod = MqttConfig.class.getMethod("mqttConnectOptions");
        assertThat(optionsMethod.isAnnotationPresent(org.springframework.context.annotation.Bean.class)).isTrue();

        Method schedulerMethod = MqttConfig.class.getMethod("mqttTaskScheduler");
        assertThat(schedulerMethod.isAnnotationPresent(org.springframework.context.annotation.Bean.class)).isTrue();
    }
}

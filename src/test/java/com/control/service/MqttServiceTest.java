package com.control.service;

import org.eclipse.paho.client.mqttv3.IMqttMessageListener;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MqttServiceTest {

    private static final String DEFAULT_TOPIC = "devices/commands";

    @Mock
    private MqttClient mqttClient;

    @InjectMocks
    private MqttService mqttService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(mqttService, "topic", DEFAULT_TOPIC);
    }

    // --- subscribe() TESTS ---

    @Test
    void subscribe_shouldSubscribeToConfiguredTopicAndHandleIncomingMessages() throws Exception {
        mqttService.subscribe();

        ArgumentCaptor<IMqttMessageListener> listenerCaptor = ArgumentCaptor.forClass(IMqttMessageListener.class);
        verify(mqttClient).subscribe(eq(DEFAULT_TOPIC), listenerCaptor.capture());

        // Trigger the captured callback to verify incoming message processing executes cleanly
        IMqttMessageListener listener = listenerCaptor.getValue();
        assertThat(listener).isNotNull();

        MqttMessage incomingMessage = new MqttMessage("TURN_ON".getBytes(StandardCharsets.UTF_8));
        listener.messageArrived(DEFAULT_TOPIC, incomingMessage);
    }

    @Test
    void subscribe_whenClientThrowsMqttException_shouldPropagateException() throws Exception {
        MqttException mqttException = new MqttException(MqttException.REASON_CODE_CLIENT_NOT_CONNECTED);
        doThrow(mqttException).when(mqttClient).subscribe(eq(DEFAULT_TOPIC), any(IMqttMessageListener.class));

        assertThatThrownBy(() -> mqttService.subscribe())
                .isSameAs(mqttException);
    }

    // --- publish() TESTS ---

    @Test
    void publish_shouldSendMessageWithQos1ToTargetTopic() throws Exception {
        mqttService.publish("devices/living-room/light", "ON");

        ArgumentCaptor<MqttMessage> messageCaptor = ArgumentCaptor.forClass(MqttMessage.class);
        verify(mqttClient).publish(eq("devices/living-room/light"), messageCaptor.capture());

        MqttMessage sentMessage = messageCaptor.getValue();
        assertThat(sentMessage.getPayload()).isEqualTo("ON".getBytes(StandardCharsets.UTF_8));
        assertThat(sentMessage.getQos()).isEqualTo(1);
    }

    @Test
    void publish_whenClientThrowsMqttException_shouldPropagateException() throws Exception {
        MqttException mqttException = new MqttException(MqttException.REASON_CODE_SERVER_CONNECT_ERROR);
        doThrow(mqttException).when(mqttClient).publish(eq("devices/led"), any(MqttMessage.class));

        assertThatThrownBy(() -> mqttService.publish("devices/led", "OFF"))
                .isSameAs(mqttException);
    }
}

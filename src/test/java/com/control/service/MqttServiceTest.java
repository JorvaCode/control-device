package com.control.service;

import org.eclipse.paho.client.mqttv3.IMqttMessageListener;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ScheduledFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MqttServiceTest {

    private static final String DEFAULT_TOPIC = "devices/commands";

    @Mock
    private MqttClient mqttClient;

    @Mock
    private MqttConnectOptions mqttConnectOptions;

    @Mock
    private TaskScheduler taskScheduler;

    private MqttService mqttService;
    private final List<Runnable> scheduledTasks = new ArrayList<>();
    private final List<Instant> scheduledTimes = new ArrayList<>();

    @BeforeEach
    void setUp() {
        mqttService = new MqttService(mqttClient, mqttConnectOptions, taskScheduler);
        ReflectionTestUtils.setField(mqttService, "topic", DEFAULT_TOPIC);

        lenient().when(taskScheduler.schedule(any(Runnable.class), any(Instant.class)))
                .thenAnswer(invocation -> {
                    scheduledTasks.add(invocation.getArgument(0));
                    scheduledTimes.add(invocation.getArgument(1));
                    return mock(ScheduledFuture.class);
                });
    }

    // --- subscribe() TESTS ---

    @Test
    void subscribe_shouldSubscribeToConfiguredTopicAndHandleIncomingMessages() throws Exception {
        mqttService.subscribe();

        ArgumentCaptor<IMqttMessageListener> listenerCaptor = ArgumentCaptor.forClass(IMqttMessageListener.class);
        verify(mqttClient).subscribe(eq(DEFAULT_TOPIC), eq(1), listenerCaptor.capture());

        IMqttMessageListener listener = listenerCaptor.getValue();
        assertThat(listener).isNotNull();

        MqttMessage incomingMessage = new MqttMessage("TURN_ON".getBytes(StandardCharsets.UTF_8));
        listener.messageArrived(DEFAULT_TOPIC, incomingMessage);
    }

    @Test
    void subscribe_whenClientThrowsMqttException_shouldPropagateException() throws Exception {
        MqttException mqttException = new MqttException(MqttException.REASON_CODE_CLIENT_NOT_CONNECTED);
        doThrow(mqttException).when(mqttClient).subscribe(eq(DEFAULT_TOPIC), eq(1), any(IMqttMessageListener.class));

        assertThatThrownBy(() -> mqttService.subscribe())
                .isSameAs(mqttException);
    }

    // --- connection lifecycle TESTS ---

    @Test
    void init_shouldRegisterCallbackThatSchedulesReconnectOnConnectionLost() throws Exception {
        mqttService.init();

        ArgumentCaptor<MqttCallback> callbackCaptor = ArgumentCaptor.forClass(MqttCallback.class);
        verify(mqttClient).setCallback(callbackCaptor.capture());

        callbackCaptor.getValue().connectionLost(new RuntimeException("broker down"));

        assertThat(scheduledTasks).hasSize(1);
    }

    @Test
    void start_shouldConnectAndSubscribeWhenBrokerIsAvailable() throws Exception {
        mqttService.init();
        mqttService.start();

        assertThat(scheduledTasks).hasSize(1);
        scheduledTasks.getFirst().run();

        verify(mqttClient).connect(mqttConnectOptions);
        verify(mqttClient).subscribe(eq(DEFAULT_TOPIC), eq(1), any(IMqttMessageListener.class));
    }

    @Test
    void start_whenConnectFails_shouldRetryWithExponentialBackoff() throws Exception {
        doThrow(new MqttException(MqttException.REASON_CODE_SERVER_CONNECT_ERROR))
                .when(mqttClient).connect(mqttConnectOptions);

        mqttService.start();
        assertThat(scheduledTasks).hasSize(1);

        Instant firstAttemptAt = Instant.now();
        scheduledTasks.getFirst().run();

        assertThat(scheduledTasks).hasSize(2);
        assertThat(Duration.between(firstAttemptAt, scheduledTimes.get(1)).toMillis())
                .isBetween(900L, 1_500L);

        Instant secondAttemptAt = Instant.now();
        scheduledTasks.get(1).run();

        assertThat(scheduledTasks).hasSize(3);
        assertThat(Duration.between(secondAttemptAt, scheduledTimes.get(2)).toMillis())
                .isBetween(1_900L, 2_500L);
        verify(mqttClient, never()).subscribe(eq(DEFAULT_TOPIC), eq(1), any(IMqttMessageListener.class));
    }

    @Test
    void start_whenSubscribeFails_shouldRetrySubscriptionEvenIfConnected() throws Exception {
        when(mqttClient.isConnected()).thenReturn(false, true);
        doThrow(new MqttException(MqttException.REASON_CODE_CLIENT_NOT_CONNECTED))
                .doNothing()
                .when(mqttClient).subscribe(eq(DEFAULT_TOPIC), eq(1), any(IMqttMessageListener.class));

        mqttService.start();
        scheduledTasks.getFirst().run();

        assertThat(scheduledTasks).hasSize(2);

        scheduledTasks.get(1).run();

        verify(mqttClient, times(1)).connect(mqttConnectOptions);
        verify(mqttClient, times(2)).subscribe(eq(DEFAULT_TOPIC), eq(1), any(IMqttMessageListener.class));
    }

    @Test
    void connectionLost_shouldReconnectAndResubscribe() throws Exception {
        mqttService.init();
        ArgumentCaptor<MqttCallback> callbackCaptor = ArgumentCaptor.forClass(MqttCallback.class);
        verify(mqttClient).setCallback(callbackCaptor.capture());

        mqttService.start();
        scheduledTasks.getFirst().run();
        verify(mqttClient, times(1)).connect(mqttConnectOptions);
        verify(mqttClient, times(1)).subscribe(eq(DEFAULT_TOPIC), eq(1), any(IMqttMessageListener.class));

        callbackCaptor.getValue().connectionLost(new RuntimeException("connection lost"));
        assertThat(scheduledTasks).hasSize(2);
        scheduledTasks.get(1).run();

        verify(mqttClient, times(2)).connect(mqttConnectOptions);
        verify(mqttClient, times(2)).subscribe(eq(DEFAULT_TOPIC), eq(1), any(IMqttMessageListener.class));
    }

    // --- publish() TESTS ---

    @Test
    void publish_shouldSendMessageWithQos1ToTargetTopic() throws Exception {
        when(mqttClient.isConnected()).thenReturn(true);

        mqttService.publish("devices/living-room/light", "ON");

        ArgumentCaptor<MqttMessage> messageCaptor = ArgumentCaptor.forClass(MqttMessage.class);
        verify(mqttClient).publish(eq("devices/living-room/light"), messageCaptor.capture());

        MqttMessage sentMessage = messageCaptor.getValue();
        assertThat(sentMessage.getPayload()).isEqualTo("ON".getBytes(StandardCharsets.UTF_8));
        assertThat(sentMessage.getQos()).isEqualTo(1);
    }

    @Test
    void publish_whenClientThrowsMqttException_shouldPropagateException() throws Exception {
        when(mqttClient.isConnected()).thenReturn(true);
        MqttException mqttException = new MqttException(MqttException.REASON_CODE_SERVER_CONNECT_ERROR);
        doThrow(mqttException).when(mqttClient).publish(eq("devices/led"), any(MqttMessage.class));

        assertThatThrownBy(() -> mqttService.publish("devices/led", "OFF"))
                .isSameAs(mqttException);
    }

    @Test
    void publish_whenBrokerUnavailable_shouldThrowClientNotConnectedWithoutPublishing() throws Exception {
        when(mqttClient.isConnected()).thenReturn(false);

        assertThatThrownBy(() -> mqttService.publish("devices/led", "OFF"))
                .isInstanceOfSatisfying(MqttException.class, e ->
                        assertThat(e.getReasonCode()).isEqualTo(MqttException.REASON_CODE_CLIENT_NOT_CONNECTED));

        verify(mqttClient, never()).publish(any(), any(MqttMessage.class));
    }
}

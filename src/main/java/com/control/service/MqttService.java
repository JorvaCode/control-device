package com.control.service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.concurrent.ScheduledFuture;

@Service
@Slf4j
@RequiredArgsConstructor
public class MqttService {

    private static final long INITIAL_RECONNECT_DELAY_MS = 1_000L;
    private static final long MAX_RECONNECT_DELAY_MS = 30_000L;

    private final MqttClient mqttClient;
    private final MqttConnectOptions mqttConnectOptions;
    private final TaskScheduler taskScheduler;

    @Value("${mqtt.topic}")
    private String topic;

    private final Object scheduleLock = new Object();
    private final IMqttMessageListener messageListener = (receivedTopic, message) -> {
        String payload = new String(message.getPayload(), StandardCharsets.UTF_8);
        System.out.println("Received [" + receivedTopic + "]: " + payload);
    };

    private volatile long reconnectDelayMs = INITIAL_RECONNECT_DELAY_MS;
    private volatile boolean subscribed = false;
    private volatile boolean shuttingDown = false;
    private ScheduledFuture<?> pendingConnect;

    @PostConstruct
    public void init() throws MqttException {
        mqttClient.setCallback(new MqttCallback() {
            @Override
            public void connectionLost(Throwable cause) {
                subscribed = false;
                reconnectDelayMs = INITIAL_RECONNECT_DELAY_MS;
                scheduleConnect(INITIAL_RECONNECT_DELAY_MS);
            }

            @Override
            public void messageArrived(String arrivedTopic, MqttMessage message) {
                // Topic-specific messages are handled by messageListener.
            }

            @Override
            public void deliveryComplete(IMqttDeliveryToken token) {
                // Nothing to do for QoS 1 delivery acknowledgements.
            }
        });
    }

    @EventListener(ApplicationReadyEvent.class)
    public void start() {
        scheduleConnect(0);
    }

    private void scheduleConnect(long delayMs) {
        synchronized (scheduleLock) {
            if (shuttingDown || (pendingConnect != null && !pendingConnect.isDone())) {
                return;
            }
            pendingConnect = taskScheduler.schedule(
                    this::connectAndSubscribe,
                    Instant.now().plusMillis(delayMs)
            );
        }
    }

    private void connectAndSubscribe() {
        synchronized (scheduleLock) {
            pendingConnect = null;
        }

        boolean connected = mqttClient.isConnected();
        if (connected && subscribed) {
            return;
        }

        try {
            if (!connected) {
                mqttClient.connect(mqttConnectOptions);
            }
            subscribe();
            subscribed = true;
            reconnectDelayMs = INITIAL_RECONNECT_DELAY_MS;
            log.info("Connected to MQTT broker and subscribed to topic {}", topic);
        } catch (MqttException e) {
            long delayMs = reconnectDelayMs;
            reconnectDelayMs = Math.min(delayMs * 2, MAX_RECONNECT_DELAY_MS);
            log.warn("MQTT connection/subscription failed ({}). Retrying in {} ms",
                    e.getMessage(), delayMs);
            scheduleConnect(delayMs);
        }
    }

    public void subscribe() throws MqttException {
        mqttClient.subscribe(topic, 1, messageListener);
    }

    public void publish(String topic, String message) throws MqttException {
        if (!mqttClient.isConnected()) {
            throw new MqttException(MqttException.REASON_CODE_CLIENT_NOT_CONNECTED);
        }

        MqttMessage mqttMessage = new MqttMessage(message.getBytes(StandardCharsets.UTF_8));
        mqttMessage.setQos(1);
        mqttClient.publish(topic, mqttMessage);
    }

    @PreDestroy
    public void stop() {
        ScheduledFuture<?> scheduled;
        synchronized (scheduleLock) {
            shuttingDown = true;
            scheduled = pendingConnect;
            pendingConnect = null;
        }
        if (scheduled != null) {
            scheduled.cancel(false);
        }
    }
}

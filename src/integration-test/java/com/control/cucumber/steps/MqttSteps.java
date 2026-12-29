package com.control.cucumber.steps;

import com.control.cucumber.context.ScenarioContext;
import com.control.cucumber.support.ApiClient;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.util.UriComponentsBuilder;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class MqttSteps {

    @Autowired
    private ApiClient apiClient;

    @Autowired
    private ScenarioContext scenarioContext;

    @Autowired
    private MqttClient mqttClient;

    @Given("the MQTT broker is unavailable")
    public void theMqttBrokerIsUnavailable() {
        when(mqttClient.isConnected()).thenReturn(false);
    }

    @When("the MQTT broker becomes available")
    public void theMqttBrokerBecomesAvailable() {
        when(mqttClient.isConnected()).thenReturn(true);
    }

    @When("I publish message {string} to topic {string} without a token")
    public void iPublishMessageToTopicWithoutAToken(String message, String topic) {
        scenarioContext.setResponse(apiClient.post(publishUrl(topic, message), null));
    }

    @When("I publish message {string} to topic {string} with a valid token")
    public void iPublishMessageToTopicWithAValidToken(String message, String topic) {
        String token = scenarioContext.getAccessToken();

        assertThat(token).as("a bearer token is required for this step").isNotBlank();

        scenarioContext.setResponse(apiClient.post(publishUrl(topic, message), token));
    }

    @Then("the MQTT message {string} should be published to topic {string}")
    public void theMqttMessageShouldBePublishedToTopic(String message, String topic) throws Exception {
        ArgumentCaptor<MqttMessage> messageCaptor = ArgumentCaptor.forClass(MqttMessage.class);

        verify(mqttClient).publish(eq(topic), messageCaptor.capture());

        MqttMessage publishedMessage = messageCaptor.getValue();
        assertThat(new String(publishedMessage.getPayload(), StandardCharsets.UTF_8))
                .as("MQTT payload")
                .isEqualTo(message);
        assertThat(publishedMessage.getQos()).as("MQTT QoS").isEqualTo(1);
    }

    @Then("no MQTT message should be published")
    public void noMqttMessageShouldBePublished() throws Exception {
        verify(mqttClient, never()).publish(any(), any(MqttMessage.class));
    }

    private String publishUrl(String topic, String message) {
        return UriComponentsBuilder.fromPath("/api/mqtt/publish")
                .queryParam("topic", topic)
                .queryParam("message", message)
                .build()
                .encode()
                .toUriString();
    }
}

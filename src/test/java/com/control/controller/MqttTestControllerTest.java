package com.control.controller;

import com.control.security.JwtAuthenticationFilter;
import com.control.service.MqttService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MqttTestController.class)
@AutoConfigureMockMvc(addFilters = false)
class MqttTestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MqttService mqttService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @BeforeEach
    void setUp() throws ServletException, IOException {
        doAnswer(invocation -> {
            HttpServletRequest req = invocation.getArgument(0);
            HttpServletResponse res = invocation.getArgument(1);
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(req, res);
            return null;
        }).when(jwtAuthenticationFilter).doFilter(any(), any(), any());
    }

    @Test
    void sendMessage_whenPublishSucceeds_shouldReturn200() throws Exception {
        doNothing().when(mqttService).publish("devices/led", "ON");

        mockMvc.perform(post("/api/mqtt/publish")
                        .param("topic", "devices/led")
                        .param("message", "ON"))
                .andExpect(status().isOk())
                .andExpect(content().string("MQTT Message Sent"));

        verify(mqttService).publish("devices/led", "ON");
    }

    @Test
    void sendMessage_whenMqttExceptionThrown_shouldReturn500WithErrorMessage() throws Exception {
        MqttException mqttException = new MqttException(MqttException.REASON_CODE_CLIENT_NOT_CONNECTED);
        doThrow(mqttException).when(mqttService).publish("devices/led", "ON");

        mockMvc.perform(post("/api/mqtt/publish")
                        .param("topic", "devices/led")
                        .param("message", "ON"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("MQTT Error: " + mqttException.getMessage()));
    }

    @Test
    void sendMessage_whenRequiredParamMissing_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(post("/api/mqtt/publish")
                        .param("topic", "devices/led"))
                .andExpect(status().is4xxClientError());

        verify(mqttService, never()).publish(any(), any());
    }
}

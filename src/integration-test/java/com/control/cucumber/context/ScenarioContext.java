package com.control.cucumber.context;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class ScenarioContext {

    private final ObjectMapper objectMapper;

    private String accessToken;
    private ResponseEntity<String> response;

    public ScenarioContext(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void reset() {
        this.accessToken = null;
        this.response = null;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public ResponseEntity<String> getResponse() {
        if (response == null) {
            throw new IllegalStateException("No HTTP response has been recorded for this scenario");
        }
        return response;
    }

    public void setResponse(ResponseEntity<String> response) {
        this.response = response;
    }

    public JsonNode getBody() {
        String body = getResponse().getBody();
        if (body == null || body.isBlank()) {
            throw new IllegalStateException("The HTTP response body is empty");
        }
        try {
            return objectMapper.readTree(body);
        } catch (Exception e) {
            throw new IllegalStateException("The HTTP response body is not valid JSON: " + body, e);
        }
    }
}

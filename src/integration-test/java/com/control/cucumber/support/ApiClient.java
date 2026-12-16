package com.control.cucumber.support;

import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ApiClient {

    private final TestRestTemplate restTemplate;

    public ApiClient(TestRestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public ResponseEntity<String> postJson(String path, Object body, String token) {
        HttpHeaders headers = baseHeaders(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return exchange(path, HttpMethod.POST, new HttpEntity<>(body, headers));
    }

    public ResponseEntity<String> post(String path, String token) {
        return exchange(path, HttpMethod.POST, new HttpEntity<>(baseHeaders(token)));
    }

    public ResponseEntity<String> get(String path, String token) {
        return exchange(path, HttpMethod.GET, new HttpEntity<>(baseHeaders(token)));
    }

    private ResponseEntity<String> exchange(String path, HttpMethod method, HttpEntity<?> entity) {
        return restTemplate.exchange(path, method, entity, String.class);
    }

    private HttpHeaders baseHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        if (token != null && !token.isBlank()) {
            headers.setBearerAuth(token);
        }
        return headers;
    }
}

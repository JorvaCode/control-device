package com.control.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.context.request.WebRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @Mock
    private WebRequest webRequest;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    void handleGlobalException_shouldReturn500AndErrorResponse() {
        long beforeCall = System.currentTimeMillis();
        Exception exception = new RuntimeException("Unexpected failure");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleGlobalException(exception, webRequest);
        long afterCall = System.currentTimeMillis();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("Unexpected failure");
        assertThat(response.getBody().getStatus()).isEqualTo(500);
        assertThat(response.getBody().getTimestamp()).isBetween(beforeCall, afterCall);
    }

    @Test
    void handleHttpMessageNotReadable_shouldReturn400WithFixedMessage() {
        HttpMessageNotReadableException exception =
                new HttpMessageNotReadableException("Malformed JSON", mock(HttpInputMessage.class));

        ResponseEntity<String> response = exceptionHandler.handleHttpMessageNotReadable(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo("Invalid JSON request body");
    }

    @Test
    void handleBadRequestExceptions_whenMissingParam_shouldReturn400WithExceptionMessage() {
        MissingServletRequestParameterException exception =
                new MissingServletRequestParameterException("topic", "String");

        ResponseEntity<String> response = exceptionHandler.handleBadRequestExceptions(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo(exception.getMessage());
    }
}

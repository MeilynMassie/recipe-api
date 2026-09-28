package com.mjm.api.recipe.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        request = new MockHttpServletRequest("GET", "/api/v1/chef");
    }

    @Test
    void resourceNotFoundReturns404WithMessageAndPath() {
        ResponseEntity<ApiError> response = handler.handleResourceNotFound(
                new ResourceNotFoundException("Chef", 9L), request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        ApiError body = response.getBody();
        assertNotNull(body);
        assertEquals(404, body.status());
        assertEquals("Not Found", body.error());
        assertEquals("Chef not found with id: 9", body.message());
        assertEquals("/api/v1/chef", body.path());
        assertNotNull(body.timestamp());
        assertTrue(body.details().isEmpty());
    }

    @Test
    void resourceNotFoundByUsernameFormatsMessage() {
        ResponseEntity<ApiError> response = handler.handleResourceNotFound(
                new ResourceNotFoundException("Chef", "melon"), request);

        assertEquals("Chef not found with username: melon", response.getBody().message());
    }

    @Test
    void invalidRequestReturns400() {
        ResponseEntity<ApiError> response = handler.handleInvalidRequest(
                new InvalidRequestException("nope"), request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("nope", response.getBody().message());
    }

    @Test
    void noResourceFoundReturns404InvalidEndpoint() {
        ResponseEntity<ApiError> response = handler.handleInvalidEndpoint(
                new NoResourceFoundException(HttpMethod.GET, "/api/v1/nope", "nope"), request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Invalid endpoint", response.getBody().message());
    }

    @Test
    void unexpectedExceptionReturns500WithoutLeakingDetails() {
        ResponseEntity<ApiError> response = handler.handleUnexpectedException(
                new IllegalStateException("db password is hunter2"), request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An unexpected error occurred", response.getBody().message());
    }

    @Test
    void validationErrorsAreCollectedPerFieldKeepingFirstMessage() {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "chef");
        bindingResult.addError(new FieldError("chef", "username", "Username required"));
        bindingResult.addError(new FieldError("chef", "password", "Password required"));
        bindingResult.addError(new FieldError("chef", "username", "second message ignored"));

        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(
                mock(MethodParameter.class), bindingResult);

        ResponseEntity<ApiError> response = handler.handleValidationErrors(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Validation failed", response.getBody().message());
        Map<String, String> details = response.getBody().details();
        assertEquals(List.of("username", "password"), List.copyOf(details.keySet()));
        assertEquals("Username required", details.get("username"));
    }
}

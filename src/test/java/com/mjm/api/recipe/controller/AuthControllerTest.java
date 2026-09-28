package com.mjm.api.recipe.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import com.mjm.api.recipe.dto.Login.LoginRequest;
import com.mjm.api.recipe.dto.Login.LoginResponse;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthController controller;

    @Test
    void loginAuthenticatesWithSubmittedCredentials() {
        LoginRequest request = new LoginRequest();
        request.setLogin("melon");
        request.setPassword("secret");

        LoginResponse result = controller.login(request);

        ArgumentCaptor<Authentication> captor = ArgumentCaptor.forClass(Authentication.class);
        verify(authenticationManager).authenticate(captor.capture());
        UsernamePasswordAuthenticationToken token = (UsernamePasswordAuthenticationToken) captor.getValue();
        assertEquals("melon", token.getPrincipal());
        assertEquals("secret", token.getCredentials());
        assertEquals("Login successful", result.getMessage());
    }

    @Test
    void loginPropagatesBadCredentials() {
        LoginRequest request = new LoginRequest();
        request.setLogin("melon");
        request.setPassword("wrong");

        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(BadCredentialsException.class, () -> controller.login(request));
    }
}

package com.mjm.api.recipe.controller;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import com.mjm.api.recipe.dto.Login.LoginRequest;
import com.mjm.api.recipe.dto.TokenResponse;
import com.mjm.api.recipe.security.ChefUserDetails;
import com.mjm.api.recipe.security.JwtService;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("${app.api.base-path}/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public TokenResponse login(@RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate( 
            new UsernamePasswordAuthenticationToken(
                loginRequest.getLogin(),
                loginRequest.getPassword()
            )
        );

        ChefUserDetails chefUserDetails = (ChefUserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(chefUserDetails);
        System.out.println("Login successful for user: " + loginRequest.getLogin());
        return new TokenResponse(token, chefUserDetails.getId());
    }
}
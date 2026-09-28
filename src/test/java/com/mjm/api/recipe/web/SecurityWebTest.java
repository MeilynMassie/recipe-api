package com.mjm.api.recipe.web;

import static org.hamcrest.Matchers.oneOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.mjm.api.recipe.config.SecurityConfig;
import com.mjm.api.recipe.controller.AuthController;
import com.mjm.api.recipe.controller.ChefController;
import com.mjm.api.recipe.controller.RecipeController;
import com.mjm.api.recipe.model.Chef;
import com.mjm.api.recipe.service.ChefService;
import com.mjm.api.recipe.service.ExtractionService;
import com.mjm.api.recipe.service.RecipeService;

@WebMvcTest(controllers = {AuthController.class, ChefController.class, RecipeController.class})
@Import(SecurityConfig.class)
class SecurityWebTest {

    private static final String LOGIN_JSON = "{\"login\":\"melon\",\"password\":\"secret\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @MockitoBean
    private ChefService chefService;

    @MockitoBean
    private RecipeService recipeService;

    @MockitoBean
    private ExtractionService extractionService;

    @Test
    void protectedEndpointsRejectAnonymousRequests() throws Exception {
        mockMvc.perform(get("/api/v1/chef/all"))
                .andExpect(status().is(oneOf(401, 403)));
        mockMvc.perform(get("/api/v1/recipe/1"))
                .andExpect(status().is(oneOf(401, 403)));

        verifyNoInteractions(chefService, recipeService);
    }

    @Test
    void loginIsPublic() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LOGIN_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Login successful"));
    }

    @Test
    @WithMockUser
    void authenticatedUserCanReachProtectedEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/chef/all"))
                .andExpect(status().isOk());
    }

    @Disabled("Known bug: BadCredentialsException is caught by the catch-all Exception handler and returned as 500")
    @Test
    void loginWithBadCredentialsReturns401() throws Exception {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Bad credentials"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LOGIN_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Disabled("Known bug: Chef entity is serialized directly, so the password hash is returned to clients")
    @Test
    @WithMockUser
    void chefResponsesNeverIncludePassword() throws Exception {
        when(chefService.getChef(1L)).thenReturn(new Chef(1L, "melon", "$2a$12$hash", "melon@gmail.com"));

        mockMvc.perform(get("/api/v1/chef").param("id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("melon"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }
}

package com.mjm.api.recipe.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.mjm.api.recipe.config.SecurityConfig;
import com.mjm.api.recipe.exception.InvalidRequestException;
import com.mjm.api.recipe.exception.ResourceNotFoundException;
import com.mjm.api.recipe.model.Recipe;
import com.mjm.api.recipe.service.ChefService;
import com.mjm.api.recipe.service.ExtractionService;
import com.mjm.api.recipe.service.IngredientService;
import com.mjm.api.recipe.service.InstructionService;
import com.mjm.api.recipe.service.RecipeService;

/**
 * Exercises the real HTTP layer (routing, JSON binding, @Valid, GlobalExceptionHandler)
 * with services mocked out.
 */
@WebMvcTest
@Import(SecurityConfig.class)
@WithMockUser
class ApiWebLayerTest {

    private static final String VALID_RECIPE = """
            {"name":"Cactus Juice","servings":2,
             "ingredients":[{"quantity":"2","unit":"whole","name":"Cactus"}],
             "instructions":[{"step_number":1,"description":"Blend"}]}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthenticationManager authenticationManager;
    @MockitoBean
    private ChefService chefService;
    @MockitoBean
    private RecipeService recipeService;
    @MockitoBean
    private IngredientService ingredientService;
    @MockitoBean
    private InstructionService instructionService;
    @MockitoBean
    private ExtractionService extractionService;

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    // ---- happy paths / routing ----

    @Test
    void createRecipeReturns201() throws Exception {
        mockMvc.perform(json(post("/api/v1/recipe/1"), VALID_RECIPE))
                .andExpect(status().isCreated());

        verify(recipeService).createRecipe(any(Recipe.class), eq(1L));
    }

    @Test
    void recipeByIdRoutesSecondPathSegmentAsRecipeId() throws Exception {
        Recipe recipe = new Recipe();
        recipe.setName("Cactus Juice");
        when(recipeService.getRecipe(2L)).thenReturn(recipe);

        mockMvc.perform(get("/api/v1/recipe/1/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Cactus Juice"));
    }

    @Test
    void ingredientListIsNotShadowedByRecipeRoute() throws Exception {
        when(ingredientService.getIngredients(5L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/recipe/5/ingredient"))
                .andExpect(status().isOk());

        verify(ingredientService).getIngredients(5L);
        verifyNoInteractions(recipeService);
    }

    @Test
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/api/v1/recipe/5/instruction/3"))
                .andExpect(status().isNoContent());

        verify(instructionService).deleteInstruction(3L);
    }

    // ---- validation ----

    @Test
    void createChefWithBlankFieldsReturns400WithFieldDetails() throws Exception {
        mockMvc.perform(json(post("/api/v1/chef"), "{\"username\":\"\",\"email\":\"a@b.c\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.details.username").value("Username required"))
                .andExpect(jsonPath("$.details.password").value("Password required"));

        verifyNoInteractions(chefService);
    }

    @Test
    void createRecipeWithoutIngredientsOrInstructionsReturns400() throws Exception {
        mockMvc.perform(json(post("/api/v1/recipe/1"), "{\"name\":\"Soup\",\"ingredients\":[],\"instructions\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.ingredients").value("List of ingredients required"))
                .andExpect(jsonPath("$.details.instructions").value("List of instructions required"));
    }

    @Test
    void createIngredientWithBlankNameReturns400() throws Exception {
        mockMvc.perform(json(post("/api/v1/recipe/1/ingredient"), "{\"quantity\":\"1\",\"unit\":\"cup\",\"name\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.name").value("Ingredient name required"));
    }

    @Test
    void createInstructionWithZeroStepReturns400() throws Exception {
        mockMvc.perform(json(post("/api/v1/recipe/1/instruction"), "{\"step_number\":0,\"description\":\"Stir\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.step_number").exists());
    }

    // ---- error mapping ----

    @Test
    void missingResourceReturns404ApiError() throws Exception {
        when(recipeService.getRecipe(99L)).thenThrow(new ResourceNotFoundException("Recipe", 99L));

        mockMvc.perform(get("/api/v1/recipe/1/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Recipe not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/api/v1/recipe/1/99"));
    }

    @Test
    void emptyPatchReturns400() throws Exception {
        doThrow(new InvalidRequestException("PATCH request body must contain at least one valid field to update"))
                .when(chefService).updateChefDetails(eq(1L), any());

        mockMvc.perform(json(patch("/api/v1/chef/1"), "{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownEndpointReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Invalid endpoint"));
    }

    // ---- known bugs: these describe the intended behavior ----

    @Disabled("Known bug: catch-all Exception handler turns ResponseStatusException(BAD_REQUEST) into 500")
    @Test
    void getChefWithoutIdOrUsernameReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/chef"))
                .andExpect(status().isBadRequest());
    }

    @Disabled("Known bug: HttpMessageNotReadableException falls through to the catch-all handler (500)")
    @Test
    void malformedJsonReturns400() throws Exception {
        mockMvc.perform(json(post("/api/v1/chef"), "{not json"))
                .andExpect(status().isBadRequest());
    }

    @Disabled("Known bug: MethodArgumentTypeMismatchException falls through to the catch-all handler (500)")
    @Test
    void nonNumericIdReturns400() throws Exception {
        mockMvc.perform(delete("/api/v1/chef/abc"))
                .andExpect(status().isBadRequest());
    }

    @Disabled("Known bug: @Positive accepts null, but instruction.step_number is NOT NULL in the DB (500 on save)")
    @Test
    void createInstructionWithoutStepNumberReturns400() throws Exception {
        mockMvc.perform(json(post("/api/v1/recipe/1/instruction"), "{\"description\":\"Stir\"}"))
                .andExpect(status().isBadRequest());
    }

    @Disabled("Known bug: Recipe.ingredients/instructions lack @Valid, so nested items are never validated")
    @Test
    void createRecipeWithInvalidNestedIngredientReturns400() throws Exception {
        String body = """
                {"name":"Soup",
                 "ingredients":[{"quantity":"1","unit":"cup","name":""}],
                 "instructions":[{"step_number":1,"description":"Stir"}]}
                """;

        mockMvc.perform(json(post("/api/v1/recipe/1"), body))
                .andExpect(status().isBadRequest());
    }
}

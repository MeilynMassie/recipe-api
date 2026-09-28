package com.mjm.api.recipe.service.impl;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

import com.mjm.api.recipe.dto.ChangeRequest.UpdateChefRequest;
import com.mjm.api.recipe.dto.ChangeRequest.UpdateIngredientRequest;
import com.mjm.api.recipe.dto.ChangeRequest.UpdateInstructionRequest;
import com.mjm.api.recipe.dto.ChangeRequest.UpdateRecipeRequest;
import com.mjm.api.recipe.model.Ingredient;

class UpdateRequestValidatorTest {

    @Test
    void emptyRequestsHaveNoUpdates() {
        assertFalse(UpdateRequestValidator.hasAnyChefUpdate(new UpdateChefRequest()));
        assertFalse(UpdateRequestValidator.hasAnyRecipeUpdate(new UpdateRecipeRequest()));
        assertFalse(UpdateRequestValidator.hasAnyIngredientUpdate(new UpdateIngredientRequest()));
        assertFalse(UpdateRequestValidator.hasAnyInstructionUpdate(new UpdateInstructionRequest()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"username", "password", "email"})
    void anySingleChefFieldCountsAsUpdate(String field) {
        UpdateChefRequest request = new UpdateChefRequest();
        ReflectionTestUtils.setField(request, field, "value");

        assertTrue(UpdateRequestValidator.hasAnyChefUpdate(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"quantity", "unit", "name", "section"})
    void anySingleIngredientFieldCountsAsUpdate(String field) {
        UpdateIngredientRequest request = new UpdateIngredientRequest();
        ReflectionTestUtils.setField(request, field, "value");

        assertTrue(UpdateRequestValidator.hasAnyIngredientUpdate(request));
    }

    @Test
    void anySingleRecipeFieldCountsAsUpdate() {
        for (String field : List.of("prep_time", "cook_time", "servings")) {
            UpdateRecipeRequest request = new UpdateRecipeRequest();
            ReflectionTestUtils.setField(request, field, 1);
            assertTrue(UpdateRequestValidator.hasAnyRecipeUpdate(request), field);
        }
        UpdateRecipeRequest named = new UpdateRecipeRequest();
        ReflectionTestUtils.setField(named, "name", "Soup");
        assertTrue(UpdateRequestValidator.hasAnyRecipeUpdate(named));
    }

    @Test
    void anySingleInstructionFieldCountsAsUpdate() {
        UpdateInstructionRequest step = new UpdateInstructionRequest();
        ReflectionTestUtils.setField(step, "step_number", 1);
        assertTrue(UpdateRequestValidator.hasAnyInstructionUpdate(step));

        UpdateInstructionRequest description = new UpdateInstructionRequest();
        ReflectionTestUtils.setField(description, "description", "Stir");
        assertTrue(UpdateRequestValidator.hasAnyInstructionUpdate(description));
    }

    // Documents current behavior: UpdateRecipeRequest exposes ingredients/instructions,
    // but they are not considered (or applied) by the recipe PATCH.
    @Test
    void recipeRequestWithOnlyIngredientsIsTreatedAsEmpty() {
        UpdateRecipeRequest request = new UpdateRecipeRequest();
        ReflectionTestUtils.setField(request, "ingredients", List.of(new Ingredient()));

        assertFalse(UpdateRequestValidator.hasAnyRecipeUpdate(request));
    }
}

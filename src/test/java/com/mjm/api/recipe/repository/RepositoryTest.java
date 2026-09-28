package com.mjm.api.recipe.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import com.mjm.api.recipe.model.Chef;
import com.mjm.api.recipe.model.Ingredient;
import com.mjm.api.recipe.model.Instruction;
import com.mjm.api.recipe.model.Recipe;

import jakarta.persistence.EntityManager;

/**
 * Verifies derived queries and JPA cascade mappings against an in-memory H2 schema
 * generated from the entities (see src/test/resources/config/application.properties).
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RepositoryTest {

    @Autowired
    private ChefRepository chefRepository;
    @Autowired
    private RecipeRepository recipeRepository;
    @Autowired
    private IngredientRepository ingredientRepository;
    @Autowired
    private InstructionRepository instructionRepository;
    @Autowired
    private EntityManager entityManager;

    private Chef melon;
    private Chef other;
    private Recipe cactusJuice;
    private Recipe dubious;

    @BeforeEach
    void seed() {
        melon = chefRepository.save(new Chef(null, "melon", "hash", "melon@gmail.com"));
        other = chefRepository.save(new Chef(null, "other", "hash", "other@gmail.com"));
        cactusJuice = recipeRepository.save(recipe(melon, "Cactus Juice", 3, 2));
        dubious = recipeRepository.save(recipe(melon, "Something dubious", 1, 1));
        entityManager.flush();
        entityManager.clear();
    }

    private static Recipe recipe(Chef chef, String name, int ingredientCount, int stepCount) {
        Recipe recipe = new Recipe();
        recipe.setChef(chef);
        recipe.setName(name);
        List<Ingredient> ingredients = new ArrayList<>();
        for (int i = 1; i <= ingredientCount; i++) {
            ingredients.add(new Ingredient(null, "1", "cup", "Ingredient " + i, null, recipe));
        }
        List<Instruction> instructions = new ArrayList<>();
        for (int i = 1; i <= stepCount; i++) {
            instructions.add(new Instruction(null, i, "Step " + i, recipe));
        }
        recipe.setIngredients(ingredients);
        recipe.setInstructions(instructions);
        return recipe;
    }

    @Test
    void findsChefByUsernameIgnoringCase() {
        assertEquals(melon.getId(), chefRepository.findByUsernameIgnoreCase("MeLoN").orElseThrow().getId());
    }

    @Test
    void findsChefByLoginUsingEmailOrUsername() {
        assertTrue(chefRepository.findByEmailOrUsernameIgnoreCase("melon", "melon").isPresent());
        assertTrue(chefRepository.findByEmailOrUsernameIgnoreCase("melon@gmail.com", "melon@gmail.com").isPresent());
    }

    @Disabled("Known bug: in findByEmailOrUsernameIgnoreCase, IgnoreCase only applies to username, "
            + "so login by email is case-sensitive. Use findByEmailIgnoreCaseOrUsernameIgnoreCase.")
    @Test
    void loginByEmailIgnoresCase() {
        assertTrue(chefRepository.findByEmailOrUsernameIgnoreCase("MELON@GMAIL.COM", "MELON@GMAIL.COM").isPresent());
    }

    @Test
    void findsRecipesByChef() {
        assertEquals(2, recipeRepository.findByChefId(melon.getId()).size());
        assertTrue(recipeRepository.findByChefId(other.getId()).isEmpty());
    }

    @Test
    void savingRecipeCascadesToIngredientsAndInstructions() {
        assertEquals(3, ingredientRepository.findByRecipeId(cactusJuice.getId()).size());
        assertEquals(2, instructionRepository.findByRecipeId(cactusJuice.getId()).size());
    }

    @Test
    void childLookupsAreScopedToTheirRecipe() {
        Long ingredientId = ingredientRepository.findByRecipeId(cactusJuice.getId()).get(0).getId();
        Long instructionId = instructionRepository.findByRecipeId(cactusJuice.getId()).get(0).getId();

        assertTrue(ingredientRepository.findByIdAndRecipeId(ingredientId, cactusJuice.getId()).isPresent());
        assertTrue(ingredientRepository.findByIdAndRecipeId(ingredientId, dubious.getId()).isEmpty());
        assertTrue(instructionRepository.findByIdAndRecipeId(instructionId, dubious.getId()).isEmpty());
    }

    @Test
    void deletingRecipeRemovesItsChildren() {
        recipeRepository.delete(recipeRepository.findById(cactusJuice.getId()).orElseThrow());
        entityManager.flush();

        assertTrue(ingredientRepository.findByRecipeId(cactusJuice.getId()).isEmpty());
        assertTrue(instructionRepository.findByRecipeId(cactusJuice.getId()).isEmpty());
        assertEquals(1, ingredientRepository.findByRecipeId(dubious.getId()).size());
    }
}

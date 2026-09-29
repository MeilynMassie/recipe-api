package com.mjm.api.recipe.repository;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mjm.api.recipe.model.Source;

public interface SourceRepository extends JpaRepository<Source, Long> {

    List<Source> findByRecipeId(Long recipeId);
    Optional<Source> findByIdAndRecipeId(Long sourceId, Long recipeId);
}

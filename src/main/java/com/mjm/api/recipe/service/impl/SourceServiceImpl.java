package com.mjm.api.recipe.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.mjm.api.recipe.exception.InvalidRequestException;
import com.mjm.api.recipe.model.Source;
import com.mjm.api.recipe.model.Recipe;
import com.mjm.api.recipe.repository.SourceRepository;
import com.mjm.api.recipe.repository.RecipeRepository;
import com.mjm.api.recipe.service.SourceService;
import com.mjm.api.recipe.exception.ResourceNotFoundException;


@Service
public class SourceServiceImpl implements SourceService {
    private SourceRepository sourceRepository;
    private RecipeRepository recipeRepository;

    public SourceServiceImpl(SourceRepository sourceRepository, RecipeRepository recipeRepository) {
        this.sourceRepository = sourceRepository;
        this.recipeRepository = recipeRepository;
    }

    @Override
    public List<Source> getSources(Long recipeId) {
        recipeRepository.findById(recipeId)
                .orElseThrow(() -> new ResourceNotFoundException("Recipe", recipeId));

        return sourceRepository.findByRecipeId(recipeId);
    }

    @Override
    public Source getSource(Long sourceId, Long recipeId) {
        return sourceRepository.findByIdAndRecipeId(sourceId, recipeId)
                .orElseThrow(() -> new ResourceNotFoundException("Source not found due to Recipe", recipeId));
    }

    @Override
    public void createSource(Source source, Long recipeId) {
        Recipe recipe = recipeRepository.findById(recipeId).orElseThrow(() -> new ResourceNotFoundException("Recipe", recipeId));
        source.setRecipe(recipe);
        sourceRepository.save(source);
    }

    @Override
    public void deleteSource(Long sourceId) {
        Source source = sourceRepository.findById(sourceId)
                .orElseThrow(() -> new ResourceNotFoundException("Source", sourceId));
        sourceRepository.delete(source);
    }

    @Override
    public void updateSourceDetails(Long sourceId, Long recipeId, Source sourceChangeRequest) {
        Source source = sourceRepository.findByIdAndRecipeId(sourceId, recipeId)
                .orElseThrow(() -> new ResourceNotFoundException("Source not found due to Recipe", recipeId));

        if (!UpdateRequestValidator.hasAnySourceUpdate(sourceChangeRequest)) {
            throw new InvalidRequestException("PATCH request body must contain at least one valid field to update");
        }

        if (sourceChangeRequest.getPublisher() != null) {  // Assuming the Source has a title field instead of quantity and unit  
            source.setPublisher(sourceChangeRequest.getPublisher());  
        }  
        if (sourceChangeRequest.getMedia_source() != null) {
            source.setMedia_source(sourceChangeRequest.getMedia_source());
        }

        sourceRepository.save(source);
    }
}
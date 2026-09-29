package com.mjm.api.recipe.service;

import java.util.List;

import com.mjm.api.recipe.model.Source;

public interface SourceService {
    List<Source> getSources(Long recipeId);
    Source getSource(Long sourceId, Long recipeId);
    void createSource(Source source, Long recipeId);
    void deleteSource(Long sourceId);
    void updateSourceDetails(Long sourceId, Long recipeId, Source source);
}
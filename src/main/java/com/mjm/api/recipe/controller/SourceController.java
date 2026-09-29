package com.mjm.api.recipe.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mjm.api.recipe.model.Source;
import com.mjm.api.recipe.service.SourceService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("${app.api.base-path}/recipe/{recipeId}/source")
public class SourceController {
    private final SourceService sourceService;

    public SourceController(SourceService sourceService) {
        this.sourceService = sourceService;
    }

    @GetMapping
    public List<Source> getSources(@PathVariable Long recipeId) {
        return sourceService.getSources(recipeId);
    }
    
    @GetMapping("/{sourceId}")
    public Source getSource(@PathVariable Long sourceId, @PathVariable Long recipeId) {
        return sourceService.getSource(sourceId, recipeId);
    }

    @PostMapping
    public ResponseEntity<Void> createSource(@Valid @RequestBody Source source, @PathVariable Long recipeId) {
        sourceService.createSource(source, recipeId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{sourceId}")
    public ResponseEntity<Void> deleteSource(@PathVariable Long sourceId) {
        sourceService.deleteSource(sourceId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{sourceId}")
    public ResponseEntity<Void> updateSourceDetails(@PathVariable Long sourceId, @PathVariable Long recipeId, @RequestBody Source source) {
        sourceService.updateSourceDetails(sourceId, recipeId, source);
        return ResponseEntity.noContent().build();
    }
}
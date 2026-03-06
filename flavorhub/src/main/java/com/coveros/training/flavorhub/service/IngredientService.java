package com.coveros.training.flavorhub.service;

import com.coveros.training.flavorhub.model.Ingredient;
import com.coveros.training.flavorhub.repository.IngredientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Service for managing ingredients
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class IngredientService {
    
    private final IngredientRepository ingredientRepository;
    
    @Transactional(readOnly = true)
    public List<Ingredient> getAllIngredients() {
        log.debug("Fetching all ingredients");
        List<Ingredient> ingredients = ingredientRepository.findAll();
        log.debug("Found {} ingredients", ingredients.size());
        return ingredients;
    }
    
    @Transactional(readOnly = true)
    public Optional<Ingredient> getIngredientById(Long id) {
        log.debug("Fetching ingredient with id: {}", id);
        Optional<Ingredient> ingredient = ingredientRepository.findById(id);
        if (ingredient.isPresent()) {
            log.debug("Ingredient found: {}", ingredient.get().getName());
        } else {
            log.warn("Ingredient not found with id: {}", id);
        }
        return ingredient;
    }
    
    @Transactional(readOnly = true)
    public Optional<Ingredient> getIngredientByName(String name) {
        log.debug("Fetching ingredient by name: {}", name);
        Optional<Ingredient> ingredient = ingredientRepository.findByNameIgnoreCase(name);
        if (ingredient.isPresent()) {
            log.debug("Ingredient found by name: {}", name);
        } else {
            log.debug("Ingredient not found by name: {}", name);
        }
        return ingredient;
    }
    
    @Transactional(readOnly = true)
    public List<Ingredient> getIngredientsByCategory(String category) {
        log.debug("Fetching ingredients by category: {}", category);
        List<Ingredient> ingredients = ingredientRepository.findByCategory(category);
        log.debug("Found {} ingredients in category: {}", ingredients.size(), category);
        return ingredients;
    }
    
    @Transactional(readOnly = true)
    public List<Ingredient> searchIngredients(String searchTerm) {
        log.debug("Searching ingredients with term: {}", searchTerm);
        List<Ingredient> results = ingredientRepository.findByNameContainingIgnoreCase(searchTerm);
        log.debug("Found {} ingredients matching search term: {}", results.size(), searchTerm);
        return results;
    }
    
    @Transactional
    public Ingredient saveIngredient(Ingredient ingredient) {
        Objects.requireNonNull(ingredient, "Ingredient cannot be null");
        
        if (ingredient.getName() == null || ingredient.getName().isBlank()) {
            throw new IllegalArgumentException("Ingredient name is required");
        }
        
        log.info("Saving ingredient: {}", ingredient.getName());
        Ingredient saved = ingredientRepository.save(ingredient);
        log.info("Ingredient saved with id: {}", saved.getId());
        return saved;
    }
    
    @Transactional
    public void deleteIngredient(Long id) {
        Objects.requireNonNull(id, "Ingredient id cannot be null");
        
        log.info("Deleting ingredient with id: {}", id);
        ingredientRepository.deleteById(id);
        log.info("Ingredient deleted with id: {}", id);
    }
}

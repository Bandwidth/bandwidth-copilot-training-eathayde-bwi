package com.coveros.training.flavorhub.service;

import com.coveros.training.flavorhub.model.Recipe;
import com.coveros.training.flavorhub.repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Service for managing recipes
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RecipeService {
    
    private final RecipeRepository recipeRepository;
    
    @Transactional(readOnly = true)
    public List<Recipe> getAllRecipes() {
        log.debug("Fetching all recipes");
        List<Recipe> recipes = recipeRepository.findAll();
        log.debug("Found {} recipes", recipes.size());
        return recipes;
    }
    
    @Transactional(readOnly = true)
    public Optional<Recipe> getRecipeById(Long id) {
        log.debug("Fetching recipe with id: {}", id);
        Optional<Recipe> recipe = recipeRepository.findById(id);
        if (recipe.isPresent()) {
            log.debug("Recipe found: {}", recipe.get().getName());
        } else {
            log.warn("Recipe not found with id: {}", id);
        }
        return recipe;
    }
    
    @Transactional(readOnly = true)
    public List<Recipe> getRecipesByDifficulty(String difficultyLevel) {
        log.debug("Fetching recipes by difficulty level: {}", difficultyLevel);
        List<Recipe> recipes = recipeRepository.findByDifficultyLevel(difficultyLevel);
        log.debug("Found {} recipes with difficulty level: {}", recipes.size(), difficultyLevel);
        return recipes;
    }
    
    @Transactional(readOnly = true)
    public List<Recipe> getRecipesByCuisine(String cuisineType) {
        log.debug("Fetching recipes by cuisine type: {}", cuisineType);
        List<Recipe> recipes = recipeRepository.findByCuisineType(cuisineType);
        log.debug("Found {} recipes with cuisine type: {}", recipes.size(), cuisineType);
        return recipes;
    }
    
    /**
     * Search recipes by name, cuisine type, or description
     * This enhanced search method supports the autocomplete feature on the home page
     * @param searchTerm the search term to match against recipe fields
     * @return list of recipes matching the search term
     */
    @Transactional(readOnly = true)
    public List<Recipe> searchRecipes(String searchTerm) {
        log.debug("Searching recipes with term: {}", searchTerm);
        List<Recipe> results = recipeRepository.findByNameContainingIgnoreCaseOrCuisineTypeContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            searchTerm, searchTerm, searchTerm);
        log.debug("Found {} recipes matching search term: {}", results.size(), searchTerm);
        return results;
    }
    
    @Transactional
    public Recipe saveRecipe(Recipe recipe) {
        Objects.requireNonNull(recipe, "Recipe cannot be null");
        
        if (recipe.getName() == null || recipe.getName().isBlank()) {
            throw new IllegalArgumentException("Recipe name is required");
        }
        
        log.info("Saving recipe: {}", recipe.getName());
        Recipe saved = recipeRepository.save(recipe);
        log.info("Recipe saved with id: {}", saved.getId());
        return saved;
    }
    
    @Transactional
    public void deleteRecipe(Long id) {
        Objects.requireNonNull(id, "Recipe id cannot be null");
        
        log.info("Deleting recipe with id: {}", id);
        recipeRepository.deleteById(id);
        log.info("Recipe deleted with id: {}", id);
    }
    
    /**
     * Get the Recipe of the Day using date-based deterministic selection
     * Uses the current date as a seed to select the same recipe for all users on a given day
     * The selection rotates daily based on the epoch day modulo total recipe count
     * @return Optional containing the recipe of the day, or empty if no recipes exist
     */
    @Transactional(readOnly = true)
    public Optional<Recipe> getRecipeOfTheDay() {
        log.debug("Fetching recipe of the day");
        
        List<Recipe> allRecipes = recipeRepository.findAll();
        
        if (allRecipes.isEmpty()) {
            log.warn("No recipes available for recipe of the day");
            return Optional.empty();
        }
        
        // Use current date as seed for deterministic daily rotation
        long daysSinceEpoch = java.time.LocalDate.now().toEpochDay();
        int recipeIndex = (int) (daysSinceEpoch % allRecipes.size());
        
        Recipe recipeOfDay = allRecipes.get(recipeIndex);
        log.debug("Recipe of the day: {} (index: {})", recipeOfDay.getName(), recipeIndex);
        
        return Optional.of(recipeOfDay);
    }
    
    /**
     * Find recipes that can be made based on available ingredients in the pantry
     * NOTE: This method is intentionally left incomplete for workshop participants
     * Participants will use GitHub Copilot to implement this recommendation logic
     */
    // TODO: Implement method to recommend recipes based on pantry ingredients
    
    /**
     * Get recipes that match specific dietary requirements or filters
     * NOTE: This is a more advanced feature to be implemented during the workshop
     */
    // TODO: Implement advanced filtering logic
}

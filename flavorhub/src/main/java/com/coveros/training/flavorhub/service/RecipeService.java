package com.coveros.training.flavorhub.service;

import com.coveros.training.flavorhub.model.Recipe;
import com.coveros.training.flavorhub.repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service for managing recipes
 */
@Service
@RequiredArgsConstructor
@Transactional
public class RecipeService {
    
    private final RecipeRepository recipeRepository;
    
    public List<Recipe> getAllRecipes() {
        return recipeRepository.findAll();
    }
    
    public Optional<Recipe> getRecipeById(Long id) {
        return recipeRepository.findById(id);
    }
    
    public List<Recipe> getRecipesByDifficulty(String difficultyLevel) {
        return recipeRepository.findByDifficultyLevel(difficultyLevel);
    }
    
    public List<Recipe> getRecipesByCuisine(String cuisineType) {
        return recipeRepository.findByCuisineType(cuisineType);
    }
    
    /**
     * Search recipes by name, cuisine type, or description
     * This enhanced search method supports the autocomplete feature on the home page
     * @param searchTerm the search term to match against recipe fields
     * @return list of recipes matching the search term
     */
    public List<Recipe> searchRecipes(String searchTerm) {
        return recipeRepository.findByNameContainingIgnoreCaseOrCuisineTypeContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            searchTerm, searchTerm, searchTerm);
    }
    
    public Recipe saveRecipe(Recipe recipe) {
        return recipeRepository.save(recipe);
    }
    
    public void deleteRecipe(Long id) {
        recipeRepository.deleteById(id);
    }
    
    /**
     * Get the Recipe of the Day using date-based deterministic selection
     * Uses the current date as a seed to select the same recipe for all users on a given day
     * The selection rotates daily based on the epoch day modulo total recipe count
     * @return Optional containing the recipe of the day, or empty if no recipes exist
     */
    public Optional<Recipe> getRecipeOfTheDay() {
        long totalRecipes = recipeRepository.count();
        
        if (totalRecipes == 0) {
            return Optional.empty();
        }
        
        // Use current date as seed for deterministic daily rotation
        long daysSinceEpoch = java.time.LocalDate.now().toEpochDay();
        int recipeIndex = (int) (daysSinceEpoch % totalRecipes);
        
        // Fetch all recipes and return the one at the calculated index
        List<Recipe> allRecipes = recipeRepository.findAll();
        return Optional.of(allRecipes.get(recipeIndex));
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
